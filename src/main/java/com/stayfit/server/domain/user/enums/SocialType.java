package com.stayfit.server.domain.user.enums;

import lombok.Getter;

@Getter
public enum SocialType {

    LOCAL("로컬"),
    NAVER("네이버"),
    GOOGLE("구글");

    private final String description;

    SocialType(String description) {
        this.description = description;
    }

    public boolean isSocial() {
        return this != LOCAL;
    }

}
