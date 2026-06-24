package com.learning.urlshortener.model;

import com.learning.urlshortener.util.Constants;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = Constants.Db.TABLE_NAME, indexes = {
        @Index(name = Constants.Db.ORIGINAL_URL_HASH_INDEX, columnList = Constants.Db.ORIGINAL_URL_HASH)
})
@Getter
@Setter
@NoArgsConstructor
public class ShortUrl {

    @Id
    @Column(name = Constants.Db.SHORT_CODE, nullable = false, updatable = false, length = 16)
    private String shortCode;

    @Column(name = Constants.Db.ORIGINAL_URL, nullable = false, length = 2048)
    private String originalUrl;

    @Column(name = Constants.Db.ORIGINAL_URL_HASH, nullable = false, length = 64)
    private String originalUrlHash;

    @Column(name = Constants.Db.CREATED_AT, nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = Constants.Db.EXPIRES_AT)
    private Instant expiresAt;

    @Column(name = Constants.Db.CLICK_COUNT, nullable = false)
    private long clickCount;

    public boolean isExpired() {
        return expiresAt != null && Instant.now().isAfter(expiresAt);
    }
}
