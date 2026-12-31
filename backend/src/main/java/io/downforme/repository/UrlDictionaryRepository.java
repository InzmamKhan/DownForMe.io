package io.downforme.repository;

import io.downforme.model.UrlDictionary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UrlDictionaryRepository extends JpaRepository<UrlDictionary, Long> {
    Optional<UrlDictionary> findByUrl(String url);
}
