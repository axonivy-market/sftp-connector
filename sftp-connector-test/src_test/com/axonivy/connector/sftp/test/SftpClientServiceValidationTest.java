package com.axonivy.connector.sftp.test;

import static com.axonivy.connector.sftp.constants.IvyVariableNames.BASE_LOCAL_DIR_VAR;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.axonivy.connector.sftp.service.SftpClientService;

import ch.ivyteam.ivy.bpm.engine.client.BpmClient;
import ch.ivyteam.ivy.bpm.engine.client.element.BpmElement;
import ch.ivyteam.ivy.bpm.engine.client.sub.SubProcessCallResult;
import ch.ivyteam.ivy.environment.AppFixture;

/**
 * Test class for path validation in SftpClientService.
 * Tests path validation indirectly through public methods that call validation internally.
 */
class SftpClientServiceValidationTest extends BaseTest {

	@BeforeEach
	void setupSecureSFTP(AppFixture fixture) {
		String resourceDir = getClass().getResource(TEST_FILE_NAME).getPath();
		resourceDir = Paths.get(resourceDir).getParent().toString();
		setVarForSFTPName(TEST_SFTP_SERVER_NAME, "usr", "password", "pwd", "", "", "true", resourceDir, fixture);
	}

	private SftpClientService initSftpClient(BpmClient bpmClient) {
		BpmElement startable = TEST_HELPER_PROCESS.elementName("openConnection(String)");
		SubProcessCallResult result = bpmClient.start()
			.subProcess(startable)
			.execute(TEST_SFTP_SERVER_NAME) 
			.subResult();	
		return result.param("sftpClient", SftpClientService.class);
	}

	@Test
	void testGetFileDataWithValidPath(BpmClient bpmClient) {
		SftpClientService sftpClient = initSftpClient(bpmClient);
		assertDoesNotThrow(() -> {
			sftpClient.getFileData("validfile.txt");
		});
		sftpClient.close();
	}

	@Test
	void testGetFileDataWithInvalidPath(BpmClient bpmClient) {
		SftpClientService sftpClient = initSftpClient(bpmClient);
		assertThrows(SecurityException.class, () -> {
			sftpClient.getFileData("../../../etc/passwd");
		});
		sftpClient.close();
	}

	@Test
	void testUploadFileWithValidLocalPath(BpmClient bpmClient) throws Exception {
		SftpClientService sftpClient = initSftpClient(bpmClient);
		String filePath = getClass().getResource(TEST_FILE_NAME).getPath();
		assertDoesNotThrow(() -> {
			sftpClient.uploadFile(filePath, "remote.txt");
		});
		sftpClient.close();
	}

	@Test
	void transfersFileRelativeToLocalBase(BpmClient bpmClient, AppFixture fixture, @TempDir Path localBase)
			throws IOException {
		setVar(TEST_SFTP_SERVER_NAME, BASE_LOCAL_DIR_VAR, localBase.toString(), fixture);
		Files.writeString(localBase.resolve("source.txt"), "file contents");
		String remoteFile = "transfer-" + UUID.randomUUID() + ".txt";
		try (SftpClientService sftpClient = initSftpClient(bpmClient)) {
			try {
				sftpClient.uploadFile("source.txt", remoteFile);
				sftpClient.downloadFile(remoteFile, "destination.txt");

				assertEquals("file contents", Files.readString(localBase.resolve("destination.txt")));
			} finally {
				sftpClient.deleteRemoteFileOrDir(remoteFile);
			}
		}
	}

	@Test
	void transfersDirectoryRelativeToLocalBase(BpmClient bpmClient, AppFixture fixture, @TempDir Path localBase)
			throws IOException {
		setVar(TEST_SFTP_SERVER_NAME, BASE_LOCAL_DIR_VAR, localBase.toString(), fixture);
		Path source = localBase.resolve("source");
		Files.createDirectories(source.resolve("empty"));
		Files.createDirectories(source.resolve("nested"));
		Files.writeString(source.resolve("nested/file.txt"), "nested contents");

		String remoteDirectory = "transfer-" + UUID.randomUUID();
		try (SftpClientService sftpClient = initSftpClient(bpmClient)) {
			sftpClient.makeRemoteDir(remoteDirectory);
			try {
				sftpClient.changeDir(remoteDirectory);
				sftpClient.uploadAllFiles("source");
				sftpClient.changeDir("..");
				sftpClient.downloadAllFiles(remoteDirectory, "destination");

				Path destination = localBase.resolve("destination");
				assertEquals("nested contents", Files.readString(destination.resolve("nested/file.txt")));
				assertTrue(Files.isDirectory(destination.resolve("empty")));
			} finally {
				sftpClient.deleteRemoteFileOrDir(remoteDirectory);
			}
		}
	}

	@Test
	void testUploadFileWithInvalidLocalPath(BpmClient bpmClient) {
		SftpClientService sftpClient = initSftpClient(bpmClient);
		assertThrows(SecurityException.class, () -> {
			sftpClient.uploadFile("../../../etc/passwd", "remote.txt");
		});
		sftpClient.close();
	}
}