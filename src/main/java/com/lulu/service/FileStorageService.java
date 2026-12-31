package com.lulu.service;

import com.lulu.common.BizException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

/** 本地磁盘文件存储：上传目录默认 ./uploads，通过 /files/** 对外访问。 */
@Slf4j
@Service
public class FileStorageService {

  private static final String AVATAR_FOLDER = "avatar";
  private static final long MAX_AVATAR_SIZE = 2L * 1024L * 1024L;
  private static final String URL_PREFIX = "/files/";

  /** 保存头像，返回相对路径（如 /files/avatar/xxx.png）。 */
  public String storeAvatar(String userId, MultipartFile file) {
    if (file == null || file.isEmpty()) {
      throw BizException.badRequest("请选择头像图片");
    }
    if (file.getSize() > MAX_AVATAR_SIZE) {
      throw BizException.badRequest("头像不能超过 2MB");
    }
    String contentType = file.getContentType();
    if (contentType == null || !contentType.startsWith("image/")) {
      throw BizException.badRequest("仅支持图片文件");
    }
    String extension = extensionOf(file.getOriginalFilename(), contentType);
    String safeUser = userId == null ? "u" : userId.replaceAll("[^A-Za-z0-9_-]", "_");
    String name = safeUser + "-" + UUID.randomUUID().toString().replace("-", "") + extension;
    try {
      Path dir = Paths.get("uploads", AVATAR_FOLDER).toAbsolutePath();
      Files.createDirectories(dir);
      file.transferTo(dir.resolve(name).toFile());
    } catch (IOException e) {
      throw new BizException(500, "头像保存失败: " + e.getMessage());
    }
    return URL_PREFIX + AVATAR_FOLDER + "/" + name;
  }

  /** 仅删除本项目上传目录内的文件，外部 URL 忽略。 */
  public void deleteIfLocal(String url) {
    if (!StringUtils.hasText(url) || !url.startsWith(URL_PREFIX)) {
      return;
    }
    String relative = url.substring(URL_PREFIX.length());
    if (relative.contains("..")) {
      return;
    }
    try {
      Files.deleteIfExists(Paths.get("uploads", relative).toAbsolutePath());
    } catch (IOException e) {
      log.warn("删除旧头像失败: {}", e.getMessage());
    }
  }

  private static String extensionOf(String filename, String contentType) {
    if (StringUtils.hasText(filename) && filename.contains(".")) {
      String ext = filename.substring(filename.lastIndexOf('.')).toLowerCase();
      if (ext.matches("\\.(png|jpg|jpeg|gif|webp|bmp)")) {
        return ext.equals(".jpeg") ? ".jpg" : ext;
      }
    }
    if ("image/gif".equals(contentType)) {
      return ".gif";
    }
    if ("image/webp".equals(contentType)) {
      return ".webp";
    }
    if ("image/bmp".equals(contentType)) {
      return ".bmp";
    }
    if ("image/jpeg".equals(contentType)) {
      return ".jpg";
    }
    return ".png";
  }
}