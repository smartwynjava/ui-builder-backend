package com.uibuilder.domain.authorization.tokenverification;

import com.uibuilder.domain.model.TokenverificationEntity;

public interface ITokenVerificationManager {
    TokenverificationEntity save(TokenverificationEntity entity);

    void delete(TokenverificationEntity entity);

    TokenverificationEntity findByTokenAndType(String token, String tokenType);

    TokenverificationEntity findByUserIdAndType(Long userId, String tokenType);
}
