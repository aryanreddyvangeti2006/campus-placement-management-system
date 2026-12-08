package com.campus.placement.service.impl;

import com.campus.placement.dto.ApplicationResponse;
import com.campus.placement.dto.UpdateRoundRequest;
import com.campus.placement.entity.*;
import com.campus.placement.entity.enums.ApplicationRound;
import com.campus.placement.exception.DuplicateApplicationException;
import com.campus.placement.exception.EligibilityException;
import com.campus.placement.exception.InvalidRoundTransitionException;
import com.campus.placement.exception.ResourceNotFoundException;
import com.campus.placement.repository.*;
import com.campus.placement.service.ApplicationService;
import com.campus.placement.service.eligibility.EligibilityEvaluator;
import com.campus.placement.service.mapper.DtoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ApplicationServiceImpl implements ApplicationService {

    /**
     * Defines the legal recruitment pipeline transitions:
     * APPLIED -> APTITUDE -> TECHNICAL -> INTERVIEW -> SELECTED
     * Any active stage can also transition to REJECTED.
     */
    private static final Map<ApplicationRound, Set<ApplicationRound>> ALLOWED_TRANSITIONS;

    static {
        Map<ApplicationRound, Set<ApplicationRound>> map = new EnumMap<>(ApplicationRound.class);
        map.put(ApplicationRound.APPLIED, Set.of(ApplicationRound.APTITUDE, ApplicationRound.REJECTED));
        map.put(ApplicationRound.APTITUDE, Set.of(ApplicationRound.TECHNICAL, ApplicationRound.REJECTED));
        map.put(ApplicationRound.TECHNICAL, Set.of(ApplicationRound.INTERVIEW, ApplicationRound.REJECTED));
        map.put(ApplicationRound.INTERVIEW, Set.of(ApplicationRound.SELECTED, ApplicationRound.REJECTED));
        map.put(ApplicationRound.SELECTED, Set.of());
        map.put(ApplicationRound.REJECTED, Set.of());
        ALLOWED_TRANSITIONS = map;
    }

    private final ApplicationRepository applicationRepository;
    private final ApplicationStatusHistoryRepository historyRepository;
    private final StudentRepository studentRepository;
    private final DriveRepository driveRepository;
    private final OfficerRepository officerRepository;
    private final EligibilityEvaluator eligibilityEvaluator;
    private final DtoMapper dtoMapper;

    public ApplicationServiceImpl(ApplicationRepository applicationRepository,
                                  ApplicationStatusHistoryRepository historyRepository,
                                  StudentRepository studentRepository,
                                  DriveRepository driveRepository,
                                  OfficerRepository officerRepository,
                                  EligibilityEvaluator eligibilityEvaluator,
                                  DtoMapper dtoMapper) {
        this.applicationRepository = applicationRepository;
        this.historyRepository = historyRepository;
        this.studentRepository = studentRepository;
        this.driveRepository = driveRepository;
        this.officerRepository = officerRepository;
        this.eligibilityEvaluator = eligibilityEvaluator;
        this.dtoMapper = dtoMapper;
    }

    @Override
    @Transactional
    public ApplicationResponse applyToDrive(Long studentUserId, Long driveId) {
        Student student = studentRepository.findByUserId(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for user ID: " + studentUserId));

        Drive drive = driveRepository.findByIdWithDetails(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("Drive not found with ID: " + driveId));

        if (applicationRepository.existsByStudentIdAndDriveId(student.getId(), drive.getId())) {
            throw new DuplicateApplicationException(
                    "You have already applied to " + drive.getCompany().getName() + " - " + drive.getJobRole());
        }

        List<String> failureReasons = eligibilityEvaluator.findFailureReasons(student, drive);
        if (!failureReasons.isEmpty()) {
            throw new EligibilityException(failureReasons);
        }

        Application application = new Application();
        application.setStudent(student);
        application.setDrive(drive);
        application.setCurrentRound(ApplicationRound.APPLIED);
        application.setRemarks("Application submitted");
        Application savedApp = applicationRepository.save(application);

        ApplicationStatusHistory initialHistory = new ApplicationStatusHistory();
        initialHistory.setApplication(savedApp);
        initialHistory.setFromRound(null);
        initialHistory.setToRound(ApplicationRound.APPLIED);
        initialHistory.setChangedByOfficer(null);
        initialHistory.setRemarks("Student applied to drive");
        ApplicationStatusHistory savedHistory = historyRepository.save(initialHistory);

        return dtoMapper.toApplicationResponse(
                savedApp,
                getAllowedNextRounds(savedApp.getCurrentRound()),
                List.of(savedHistory)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicationResponse> getMyApplications(Long studentUserId) {
        Student student = studentRepository.findByUserId(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for user ID: " + studentUserId));

        return applicationRepository.findByStudentIdWithDetails(student.getId()).stream()
                .map(app -> {
                    List<ApplicationStatusHistory> history =
                            historyRepository.findByApplicationIdOrderByChangedAtAsc(app.getId());
                    return dtoMapper.toApplicationResponse(
                            app,
                            getAllowedNextRounds(app.getCurrentRound()),
                            history
                    );
                })
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicationResponse> getApplicantsForDrive(Long driveId, ApplicationRound roundFilter) {
        if (!driveRepository.existsById(driveId)) {
            throw new ResourceNotFoundException("Drive not found with ID: " + driveId);
        }

        List<Application> applications = (roundFilter == null)
                ? applicationRepository.findByDriveIdWithDetails(driveId)
                : applicationRepository.findByDriveIdAndRoundWithDetails(driveId, roundFilter);

        return applications.stream()
                .map(app -> {
                    List<ApplicationStatusHistory> history =
                            historyRepository.findByApplicationIdOrderByChangedAtAsc(app.getId());
                    return dtoMapper.toApplicationResponse(
                            app,
                            getAllowedNextRounds(app.getCurrentRound()),
                            history
                    );
                })
                .toList();
    }

    @Override
    @Transactional
    public ApplicationResponse updateApplicationRound(Long officerUserId, Long applicationId, UpdateRoundRequest request) {
        Officer officer = officerRepository.findByUserId(officerUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Officer profile not found for user ID: " + officerUserId));

        Application application = applicationRepository.findByIdWithDetails(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with ID: " + applicationId));

        ApplicationRound currentRound = application.getCurrentRound();
        ApplicationRound targetRound = request.getTargetRound();
        Set<ApplicationRound> allowed = ALLOWED_TRANSITIONS.getOrDefault(currentRound, Set.of());

        if (!allowed.contains(targetRound)) {
            throw new InvalidRoundTransitionException(String.format(
                    "Invalid transition from %s to %s. Allowed next rounds: %s",
                    currentRound, targetRound, allowed));
        }

        application.setCurrentRound(targetRound);
        application.setRemarks(request.getRemarks());
        Application savedApp = applicationRepository.save(application);

        ApplicationStatusHistory historyEntry = new ApplicationStatusHistory();
        historyEntry.setApplication(savedApp);
        historyEntry.setFromRound(currentRound);
        historyEntry.setToRound(targetRound);
        historyEntry.setChangedByOfficer(officer);
        historyEntry.setRemarks(request.getRemarks());
        historyRepository.save(historyEntry);

        List<ApplicationStatusHistory> fullHistory =
                historyRepository.findByApplicationIdOrderByChangedAtAsc(savedApp.getId());

        return dtoMapper.toApplicationResponse(
                savedApp,
                getAllowedNextRounds(savedApp.getCurrentRound()),
                fullHistory
        );
    }

    private List<ApplicationRound> getAllowedNextRounds(ApplicationRound currentRound) {
        return ALLOWED_TRANSITIONS.getOrDefault(currentRound, Set.of()).stream()
                .sorted()
                .toList();
    }
}
