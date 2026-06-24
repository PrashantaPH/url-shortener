package com.learning.urlshortener.repository;

import com.learning.urlshortener.model.ShortUrl;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link ShortUrl} (PostgreSQL is the source of truth).
 */
@Repository
public interface ShortUrlRepository extends JpaRepository<ShortUrl, String> {

    /**
     * Looks up an existing short link for a given long URL via the indexed hash column,
     * enabling deduplication (the same URL maps to the same short code).
     */
    Optional<ShortUrl> findByOriginalUrlHash(String originalUrlHash);

    /**
     * Atomically increments {@code clickCount} by 1 directly in the database, avoiding a
     * read-modify-write race.
     *
     * @return the number of rows updated (1 if the code exists, 0 otherwise).
     */
    @Modifying
    @Query("update ShortUrl s set s.clickCount = s.clickCount + 1 where s.shortCode = :shortCode")
    int incrementClickCount(@Param("shortCode") String shortCode);

    /** Returns a bounded page of short URLs (admin "list all" helper). */
    @Query("select s from ShortUrl s order by s.createdAt desc")
    List<ShortUrl> findAllOrdered(Limit limit);
}

