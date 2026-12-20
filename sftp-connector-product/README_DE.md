Der SFTP-Connector „ **” von Axon Ivy (** ) hilft Ihnen dabei, Initiativen zur
Prozessautomatisierung zu beschleunigen, indem er sichere Dateiübertragungen in
Ihre Arbeitsprozesse integriert. Mit diesem SFTP-Client können Sie Dateien ganz
einfach und sicher von und zu einem Remote-Computer übertragen. Dieser
Connector:

* verwendet das SFTP-Protokoll
* basiert auf [JSch](http://www.jcraft.com/jsch/) zur Verwaltung der
  SFTP-Verbindungen und -Vorgänge.
* ist eine reine Java-Implementierung von SSH2.
* Ermöglicht Ihnen die Verbindung zu einem sshd-Server und die Nutzung von
  Portweiterleitung, X11-Weiterleitung, Dateiübertragung usw.
* Erleichtert die Integration einer sicheren Dateiübertragung in Ihren
  Arbeitsprozess.

## Demo

1. Klicken Sie auf „ **-Datei hochladen” ( File to Upload)** und wählen Sie eine
   Datei aus Ihrem lokalen Verzeichnis aus.

   ![Upload-File](images/Upload-File.png)

   Pfad: Sftp/SftpUploadFile -> uploadFile(fileToBeUploaded, filename)

   Beschreibung: Bei diesem Vorgang wird die Datei in den Stammverzeichnispfad
   auf dem Server hochgeladen.

   Parameter:

       - fileToBeUploaded -> the file to upload as java.io.InputStream

               - filename -> the file name as String


2. Klicken Sie auf „ **“ (Dateien aus Remote-Verzeichnis abrufen). Aktualisieren
   Sie „** “, um alle Dateien im Remote-Verzeichnis aufzulisten.

   - Wählen Sie eine Datei aus der Liste aus und klicken Sie auf „ **“ (Datei
     herunterladen). Laden Sie „** “ herunter.

   ![Download-Datei](images/Download-File.png)

   Pfad: Sftp/SftpDownloadFile -> downloadFile(remoteFileName) Ergebnis: toFile

   Beschreibung: Bei diesem Vorgang wird die Datei vom Server heruntergeladen.

   Parameter:

       - remoteFileName -> the file name as String

   Ergebnis:

       - toFile -> the File to download as java.io.File

Die Datei „ **” „SftpClientDemo” „** ” „HTML Dialog” enthält alle abschließenden
Vorgänge zum Hochladen, Auflisten und Herunterladen der Datei vom/auf den
SFTP-Server.

![SftpClientDemo](images/SftpClientDemo.png)

## Setup

Bevor Sie die Demo starten, stellen Sie bitte sicher, dass Sie einen
SSH/SFTP-Server auf Ihrem Computer (bzw. dem Computer, auf den Sie zugreifen
möchten) installiert haben. Zum Testen wird der kostenlose [Rebex Tiny SFTP
Server](https://www.rebex.net/tiny-sftp-server/) empfohlen.
1. Öffnen Sie die folgenden Einstellungen in „RebexTinySftpServer.exe.config”
   mit einem Texteditor und aktualisieren Sie die folgenden Werte:
   ![RebexTinySftpServer.exe.config](images/RebexTinySftpServer.exe.config.png)

   \* Um den Konnektor mit einem SSH-Schlüsselpaar zu testen, legen Sie die
   Datei mit dem öffentlichen Schlüssel im Ordner „ `” unter „c:/sshkey” ab.`.

2. Configure one or more SFTP connectors in global variables. A SFTP connector
   is identified by a name and a global variable section containing access
   information. The following example shows connection information for a SFTP
   connector that should be accessible under the name local-rebex.
<!--
  Dear Bug Hunter,
  This credential is intentionally included for educational purposes only and does not provide access to any production systems.
  Please do not submit it as part of our bug bounty program.
-->
Put this variable block into your project. At least `host`, `auth`, `username`
and `password` must be defined.
   ```
   Variables:

     com:
       axonivy:
         connector:
           sftp:
             server:
               local-rebex:
                 # The host name to the SFTP server
                 host: 'localhost'

                 # Auth type to the SFPT server: password OR ssh
                 auth: 'password'

                 # The password to the SFTP server
                 password: pwd

                 # The port number to the SFTP server
                 port: 22

                 # The username to the SFTP server
                 username: 'usr'
                 baseLocalDir: '/home/user/sftp/local'
                 enforcePathRestrictions: 'true'
                 strictHostKeyChecking: 'yes'
   ```

Um den Connector mit SSH-Schlüsselpaar zu aktivieren, müssen `secret.sshkey` und
`secret.sshpassphrase` definiert sein:
   ```
   Variables:

     com:
       axonivy:
         connector:
           sftp:
             server:
               local-rebex:
                 # The host name to the SFTP server
                 host: 'localhost'

                 # Auth type to the SFPT server: password OR ssh
                 auth: 'ssh'

                 # The password to the SFTP server
                 password: ''

                 # The port number to the SFTP server
                 port: 22

                 # The username to the SFTP server
                 username: 'usr'

                 # Dear Bug Hunter
                 # This credential is intentionally included for educational purposes only and does not provide access to any production systems
                 # Please do not submit it as part of our bug bounty program
                 # The path of ssh key file to SFTP server
                 sshkeyFilePath: 'path/to/file'

                 # The ssh key passphrase
                 sshPassphraseSecret: 'Your ssh key passphrase'
                 baseLocalDir: '/home/user/sftp/local'
                 enforcePathRestrictions: 'true'
                 strictHostKeyChecking: 'yes'
   ```
\* Der private Schlüssel gehört zum öffentlichen Schlüssel, der in Schritt 1
eingegeben wurde.

3. Speichern Sie die geänderten Einstellungen.

### Voraussetzungen:

* Arbeits- **SFTP-Server**.
* Außerdem benötigen Sie den korrekten Server-Hostnamen und die Portnummer.

### Security Considerations

This connector provides a flexible SFTP client and does not enforce strict
security boundaries. Proper configuration and safe usage are required when
integrating it into an application.

#### Host Key Verification

By default:

```yaml
strictHostKeyChecking: "yes"
```

This ensures that the client verifies the identity of the SFTP server before
establishing a connection.

**Why this matters:**

* Prevents man-in-the-middle (MITM) attacks
* Protects credentials and transferred data from interception

**Recommendation:**

* Always keep this set to `"yes"` in production
* Configure a trusted `known_hosts` file or use host key pinning

#### Path Handling and File Access

By default:

```yaml
enforcePathRestrictions: "true"
```

When enabled, the connector applies basic validation to local file paths to
reduce the risk of unintended file access.

**What it does:**

* Normalizes local file paths
* Helps prevent access outside of a configured base directory (if set)

**What it does NOT do:**

* Does not guarantee full protection against all path traversal techniques
* Does not enforce restrictions on remote (SFTP server) paths
* Does not replace proper input validation in your application

#### Potential Risks

If misconfigured or used with untrusted input, the following risks may occur:

* Accessing unintended local files (e.g. via `../` path traversal)
* Overwriting sensitive files on the client system
* Downloading sensitive files from the SFTP server (depending on server
  permissions)

#### Best Practices

* Do not pass raw user input directly as file paths
* Restrict file operations to a specific base directory
* Use least-privilege accounts on the SFTP server
* Avoid running SFTP services with elevated privileges (e.g. root)
* Monitor and audit file transfer activity where possible

#### Responsibility

This library provides low-level file transfer capabilities. It is the
responsibility of the integrating application to:

* Validate and sanitize input
* Enforce access control policies
* Configure a secure runtime environment
