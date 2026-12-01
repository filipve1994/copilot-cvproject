package com.filipve1994.cvplatform.api;

import com.filipve1994.cvplatform.domain.CvProfile;
import com.filipve1994.cvplatform.domain.CvProfileRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PdfController {
  private final CvProfileRepository repository;
  public PdfController(CvProfileRepository repository) { this.repository = repository; }

  @GetMapping("/public/cvs/{slug}/pdf")
  public ResponseEntity<byte[]> publicPdf(@PathVariable String slug) throws Exception { return export(repository.findBySlugAndPublishedTrue(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND))); }

  @GetMapping("/cvs/{slug}/pdf")
  public ResponseEntity<byte[]> privatePdf(@PathVariable String slug, Authentication auth) throws Exception {
    CvProfile cv = repository.findBySlug(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CV_ADMIN"));
    if (!admin && (!(auth instanceof JwtAuthenticationToken jwt) || !cv.getOwnerSubject().equals(jwt.getToken().getSubject()))) throw new AccessDeniedException("You cannot export this CV");
    return export(cv);
  }

  private ResponseEntity<byte[]> export(CvProfile cv) throws Exception {
    List<String> lines = new ArrayList<>();
    lines.add(cv.getName()); lines.add("Professional profile | Layout: " + cv.getLayoutId()); lines.add("");
    var data = new com.fasterxml.jackson.databind.ObjectMapper().readTree(cv.getDataJson());
    var general = data.path("general");
    lines.add(join(general.path("title").asText(), general.path("email").asText(), general.path("phone").asText(), general.path("address").asText(), general.path("linkedin").asText()));
    lines.add(""); lines.add("PROFILE"); lines.addAll(wrap(data.path("intro").asText("")));
    if (visible(data, "skills")) { lines.add(""); lines.add("TECHNICAL SKILLS"); for (var skill : data.path("skills")) lines.add(skill.path("category").asText() + ": " + arrayText(skill.path("items"))); }
    if (visible(data, "experience")) { lines.add(""); lines.add("PROFESSIONAL EXPERIENCE"); for (var exp : data.path("experiences")) { lines.add(exp.path("customer").asText() + " | " + exp.path("from").asText() + " - " + exp.path("to").asText() + " | " + exp.path("location").asText()); lines.add(exp.path("role").asText() + " — " + exp.path("project").asText()); for (var task : exp.path("responsibilities")) lines.add("• " + task.asText()); lines.add("Environment: " + arrayText(exp.path("environment"))); lines.add(""); } }
    byte[] bytes;
    try (PDDocument doc = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      var regular = new PDType1Font(Standard14Fonts.FontName.HELVETICA); var bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
      PDPage page = new PDPage(PDRectangle.A4); doc.addPage(page); PDPageContentStream stream = new PDPageContentStream(doc, page);
      float y = 790;
      for (int i = 0; i < lines.size(); i++) {
        String line = safe(lines.get(i));
        if (y < 55) { stream.close(); page = new PDPage(PDRectangle.A4); doc.addPage(page); stream = new PDPageContentStream(doc, page); y = 790; }
        stream.beginText(); stream.setFont(i == 0 ? bold : regular, i == 0 ? 20 : 10); stream.newLineAtOffset(48, y); stream.showText(line); stream.endText(); y -= i == 0 ? 30 : 16;
      }
      stream.close(); doc.save(out); bytes = out.toByteArray();
    }
    HttpHeaders headers = new HttpHeaders(); headers.setContentType(MediaType.APPLICATION_PDF); headers.setContentDisposition(ContentDisposition.attachment().filename(cv.getSlug() + ".pdf").build());
    return ResponseEntity.ok().headers(headers).body(bytes);
  }
  private boolean visible(com.fasterxml.jackson.databind.JsonNode data, String id) { return data.path("sections").path(id).asBoolean(true); }
  private String arrayText(com.fasterxml.jackson.databind.JsonNode array) { List<String> values = new ArrayList<>(); array.forEach(value -> values.add(value.asText())); return String.join(", ", values); }
  private String join(String... values) { return java.util.Arrays.stream(values).filter(v -> !v.isBlank()).collect(java.util.stream.Collectors.joining(" | ")); }
  private List<String> wrap(String value) { List<String> result = new ArrayList<>(); if (value == null || value.isBlank()) return result; for (int i = 0; i < value.length(); i += 100) result.add(value.substring(i, Math.min(i + 100, value.length()))); return result; }
  private String safe(String value) { return value.replaceAll("[^\\x20-\\x7E]", "?"); }
}
