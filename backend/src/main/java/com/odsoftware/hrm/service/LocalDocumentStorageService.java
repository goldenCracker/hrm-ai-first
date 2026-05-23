package com.odsoftware.hrm.service;

import com.odsoftware.hrm.config.DocumentStorageProperties;
import com.odsoftware.hrm.exception.InvalidRequestException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class LocalDocumentStorageService {

	private static final byte[] PDF_MAGIC = "%PDF-".getBytes(java.nio.charset.StandardCharsets.US_ASCII);

	private final DocumentStorageProperties properties;

	public LocalDocumentStorageService(DocumentStorageProperties properties) {
		this.properties = properties;
	}

	public StoredDocument storePdf(UUID tenantId, MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new InvalidRequestException("Document file is required");
		}

		String originalFilename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().trim();
		if (originalFilename.isBlank()) {
			throw new InvalidRequestException("Document filename is required");
		}
		if (!originalFilename.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
			throw new InvalidRequestException("Only PDF uploads are allowed");
		}
		String contentType = file.getContentType();
		if (contentType != null && !contentType.isBlank() && !"application/pdf".equalsIgnoreCase(contentType.trim())) {
			throw new InvalidRequestException("Only PDF uploads are allowed");
		}

		byte[] bytes = toBytes(file);
		if (!hasPdfMagicHeader(bytes)) {
			throw new InvalidRequestException("Only PDF uploads are allowed");
		}

		String storedFilename = UUID.randomUUID() + ".pdf";
		Path tenantDirectory = rootPath().resolve(tenantId.toString()).normalize();
		Path targetPath = tenantDirectory.resolve(storedFilename).normalize();
		ensurePathWithinRoot(targetPath);
		writeFile(tenantDirectory, targetPath, bytes);

		return new StoredDocument(
				originalFilename,
				storedFilename,
				"application/pdf",
				(long) bytes.length,
				sha256(bytes),
				tenantId + "/" + storedFilename);
	}

	public byte[] loadBytes(String storagePath) {
		if (storagePath == null || storagePath.isBlank()) {
			throw new InvalidRequestException("Document storage path is invalid");
		}
		Path targetPath = rootPath().resolve(storagePath).normalize();
		ensurePathWithinRoot(targetPath);
		try {
			return Files.readAllBytes(targetPath);
		}
		catch (IOException exception) {
			throw new InvalidRequestException("Stored document file is not available");
		}
	}

	public boolean deleteIfExists(String storagePath) {
		if (storagePath == null || storagePath.isBlank()) {
			throw new InvalidRequestException("Document storage path is invalid");
		}
		Path targetPath = rootPath().resolve(storagePath).normalize();
		ensurePathWithinRoot(targetPath);
		try {
			return Files.deleteIfExists(targetPath);
		}
		catch (IOException exception) {
			throw new IllegalStateException("Unable to delete stored document file", exception);
		}
	}

	private Path rootPath() {
		return Path.of(properties.getStorageRoot()).toAbsolutePath().normalize();
	}

	private void writeFile(Path tenantDirectory, Path targetPath, byte[] bytes) {
		try {
			Files.createDirectories(tenantDirectory);
			Files.write(targetPath, bytes);
		}
		catch (IOException exception) {
			throw new IllegalStateException("Unable to store document file", exception);
		}
	}

	private byte[] toBytes(MultipartFile file) {
		try {
			return file.getBytes();
		}
		catch (IOException exception) {
			throw new InvalidRequestException("Unable to read document upload");
		}
	}

	private boolean hasPdfMagicHeader(byte[] bytes) {
		if (bytes.length < PDF_MAGIC.length) {
			return false;
		}
		for (int index = 0; index < PDF_MAGIC.length; index += 1) {
			if (bytes[index] != PDF_MAGIC[index]) {
				return false;
			}
		}
		return true;
	}

	private void ensurePathWithinRoot(Path targetPath) {
		if (!targetPath.startsWith(rootPath())) {
			throw new InvalidRequestException("Document storage path is invalid");
		}
	}

	private String sha256(byte[] bytes) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			return HexFormat.of().formatHex(digest.digest(bytes));
		}
		catch (NoSuchAlgorithmException exception) {
			throw new IllegalStateException("SHA-256 digest is not available", exception);
		}
	}

	public record StoredDocument(
			String originalFilename,
			String storedFilename,
			String contentType,
			Long fileSizeBytes,
			String checksum,
			String storagePath) {
	}
}
