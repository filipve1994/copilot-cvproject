package com.filipve1994.cvplatform.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.filipve1994.cvplatform.domain.CvProfile;
import com.filipve1994.cvplatform.domain.CvProfileRepository;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class CvController {
  private final CvProfileRepository repository;
  private final ObjectMapper mapper;
  public CvController(CvProfileRepository repository, ObjectMapper mapper) { this.repository = repository; this.mapper = mapper; }

  @GetMapping("/health") public java.util.Map<String, String> health() { return java.util.Map.of("status", "UP", "service", "cv-platform-api"); }

  @GetMapping("/cvs")
  public List<CvResponse> list(@RequestParam(required = false) String q, Authentication auth) {
    if (isAdmin(auth)) return (q == null || q.isBlank() ? repository.findAll() : repository.findByNameContainingIgnoreCaseOrderByUpdatedAtDesc(q)).stream().map(this::response).toList();
    String subject = subject(auth);
    return (q == null || q.isBlank() ? repository.findByOwnerSubjectOrderByUpdatedAtDesc(subject) : repository.findByNameContainingIgnoreCaseOrderByUpdatedAtDesc(q).stream().filter(cv -> cv.getOwnerSubject().equals(subject)).toList()).stream().map(this::response).toList();
  }

  @GetMapping("/cvs/{slug}")
  public CvResponse get(@PathVariable String slug, Authentication auth) { CvProfile cv = find(slug); requireManage(cv, auth); return response(cv); }

  @PostMapping("/cvs")
  @ResponseStatus(HttpStatus.CREATED)
  public CvResponse create(@Valid @RequestBody CvRequest request, Authentication auth) {
    String slug = normalize(request.slug(), request.name());
    if (repository.findBySlug(slug).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Slug already exists");
    return response(repository.save(new CvProfile(slug, request.name().trim(), subject(auth), request.published(), request.layoutId(), write(request.data()))));
  }

  @PutMapping("/cvs/{slug}")
  public CvResponse update(@PathVariable String slug, @Valid @RequestBody CvRequest request, Authentication auth) {
    CvProfile cv = find(slug); requireManage(cv, auth);
    String nextSlug = normalize(request.slug(), request.name());
    repository.findBySlug(nextSlug).filter(existing -> !existing.getId().equals(cv.getId())).ifPresent(existing -> { throw new ResponseStatusException(HttpStatus.CONFLICT, "Slug already exists"); });
    cv.update(nextSlug, request.name().trim(), request.published(), request.layoutId(), write(request.data()));
    return response(repository.save(cv));
  }

  @DeleteMapping("/cvs/{slug}") @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable String slug, Authentication auth) { CvProfile cv = find(slug); requireManage(cv, auth); repository.delete(cv); }

  @GetMapping("/public/cvs/{slug}")
  public CvResponse publicProfile(@PathVariable String slug) { return response(repository.findBySlugAndPublishedTrue(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND))); }

  private CvProfile find(String slug) { return repository.findBySlug(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)); }
  private void requireManage(CvProfile cv, Authentication auth) { if (!isAdmin(auth) && !cv.getOwnerSubject().equals(subject(auth))) throw new AccessDeniedException("You cannot manage this CV"); }
  private boolean isAdmin(Authentication auth) { return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CV_ADMIN")); }
  private String subject(Authentication auth) { if (auth instanceof JwtAuthenticationToken jwt) return jwt.getToken().getSubject(); throw new AccessDeniedException("OIDC login required"); }
  private String normalize(String slug, String name) { String value = slug == null || slug.isBlank() ? name.toLowerCase().replaceAll("[^a-z0-9]+", "-") : slug.toLowerCase(); value = value.replaceAll("^-|-$", ""); return value.isBlank() ? UUID.randomUUID().toString() : value; }
  private String write(JsonNode data) { try { return mapper.writeValueAsString(data); } catch (Exception e) { throw new IllegalArgumentException("Invalid CV data", e); } }
  private CvResponse response(CvProfile cv) { try { return new CvResponse(cv.getId(), cv.getVersion(), cv.getSlug(), cv.getName(), cv.isPublished(), cv.getLayoutId(), mapper.readTree(cv.getDataJson()), cv.getCreatedAt(), cv.getUpdatedAt(), cv.isPublished() ? "/cv/" + cv.getSlug() : null); } catch (Exception e) { throw new IllegalStateException("Stored CV data is invalid", e); } }
}
