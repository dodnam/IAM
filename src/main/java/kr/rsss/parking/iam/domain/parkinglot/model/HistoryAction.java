package kr.rsss.parking.iam.domain.parkinglot.model;

import lombok.Getter;

@Getter
public enum HistoryAction {
    INSERT("등록"),
    UPDATE("수정"),
    DELETE("삭제");

    private final String description;

    HistoryAction(String description) {
        this.description = description;
    }

}
