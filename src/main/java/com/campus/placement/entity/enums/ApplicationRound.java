package com.campus.placement.entity.enums;

/**
 * Recruitment round stages matching applications.current_round
 * and application_status_history.from_round / to_round.
 */
public enum ApplicationRound {
    APPLIED,
    APTITUDE,
    TECHNICAL,
    INTERVIEW,
    SELECTED,
    REJECTED
}
