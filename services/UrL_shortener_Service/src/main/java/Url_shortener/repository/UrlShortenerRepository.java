package Url_shortener.repository;

import Url_shortener.domain.UrlShortener;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface UrlShortenerRepository extends JpaRepository<UrlShortener, String> {

}