package com.example.task_checklist.attach;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class AttachStorageService {

	private final Path uploadDir;

	public AttachStorageService(@Value("${app.upload.dir:uploads/attachments}") String uploadDir) {

		this.uploadDir = Path.of(uploadDir).toAbsolutePath().normalize();
	}

	/**
	 * 保存済みファイルを取得する
	 */
	public Resource load(String storedName) throws IOException {

		if (storedName == null || storedName.isBlank()) {
			throw new IOException("保存ファイル名がありません。");
		}

		Path target = uploadDir.resolve(storedName).normalize();

		if (!target.startsWith(uploadDir) || !Files.isRegularFile(target)) {
			throw new IOException("ファイルが見つかりません。");
		}

		Resource resource = new UrlResource(target.toUri());

		if (!resource.exists() || !resource.isReadable()) {
			throw new IOException("ファイルを読み込めません。");
		}

		return resource;
	}

	/**
	 * ファイルをローカルに保存する 保存したファイル名を返す
	 */
	public String save(MultipartFile file) throws IOException {

		Files.createDirectories(uploadDir);

		String originalFilename = file.getOriginalFilename();

		String extension = "";

		if (originalFilename != null) {
			String filename = originalFilename.replace("\\", "/");
			int slashIndex = filename.lastIndexOf("/");
			filename = filename.substring(slashIndex + 1);

			int dotIndex = filename.lastIndexOf(".");
			if (dotIndex > 0) {
				extension = filename.substring(dotIndex);

				// 拡張子が長すぎる場合は切り詰める
				if (extension.length() > 100) {
					extension = extension.substring(0, 100);
				}
			}
		}

		String storedName = UUID.randomUUID() + extension;
		Path target = uploadDir.resolve(storedName).normalize();

		// 保存先がアップロードディレクトリ内であることを確認
		if (!target.startsWith(uploadDir)) {
			throw new IOException("不正な保存先です。");
		}

		try (InputStream inputStream = file.getInputStream()) {
			Files.copy(inputStream, target);
		}

		return storedName;
	}

	/**
	 * 保存済みファイルを削除する
	 */
	public void delete(String storedName) throws IOException {

		if (storedName == null || storedName.isBlank()) {
			return;
		}

		Path target = uploadDir.resolve(storedName).normalize();

		if (!target.startsWith(uploadDir)) {
			throw new IOException("不正なファイルパスです。");
		}

		Files.deleteIfExists(target);
	}
}