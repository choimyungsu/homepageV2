package com.j1it.site.controller;

import com.j1it.site.domain.Attachment;
import com.j1it.site.domain.BoardPost;
import com.j1it.site.mapper.AttachmentMapper;
import com.j1it.site.mapper.BoardPostMapper;
import com.j1it.site.service.FileService;
import com.j1it.site.service.SiteService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class BoardController {

    private final SiteService siteService;
    private final BoardPostMapper boardPostMapper;
    private final AttachmentMapper attachmentMapper;
    private final FileService fileService;

    private static final int PAGE_SIZE = 10;

    @GetMapping("/board")
    public String list(@RequestParam(required = false) String type,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "1") int page, Model model) {
        siteService.applyCommon(model);
        model.addAttribute("activeNav", "BOARD");
        int offset = Math.max(0, (page - 1) * PAGE_SIZE);
        List<BoardPost> posts = boardPostMapper.search(type, keyword, PAGE_SIZE, offset);
        int total = boardPostMapper.countSearch(type, keyword);
        model.addAttribute("posts", posts);
        model.addAttribute("type", type == null ? "" : type);
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("page", page);
        model.addAttribute("totalPages", Math.max(1, (int) Math.ceil(total / (double) PAGE_SIZE)));
        return "public/board";
    }

    @GetMapping("/board/{id}")
    public String detail(@PathVariable Long id, Model model) {
        BoardPost post = boardPostMapper.findById(id);
        if (post == null) return "redirect:/board";
        boardPostMapper.increaseView(id);
        siteService.applyCommon(model);
        model.addAttribute("activeNav", "BOARD");
        model.addAttribute("post", post);
        List<Attachment> files = attachmentMapper.findByTarget("BOARD", id);
        model.addAttribute("attachments", files);
        return "public/board-detail";
    }

    @GetMapping("/board/download/{attachmentId}")
    public ResponseEntity<Resource> download(@PathVariable Long attachmentId) {
        Attachment a = attachmentMapper.findById(attachmentId);
        if (a == null) return ResponseEntity.notFound().build();
        Path path = fileService.getRoot().resolve(a.getStoredName()).normalize();
        if (!path.startsWith(fileService.getRoot()) || !java.nio.file.Files.exists(path)) {
            return ResponseEntity.notFound().build();
        }
        String encoded = URLEncoder.encode(a.getOriginalName(), StandardCharsets.UTF_8).replace("+", "%20");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encoded)
                .contentType(a.getContentType() != null ? MediaType.parseMediaType(a.getContentType()) : MediaType.APPLICATION_OCTET_STREAM)
                .body(new FileSystemResource(path));
    }
}
