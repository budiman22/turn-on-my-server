package id.ckom.remote;

import android.content.Context;

/**
 * Teks antarmuka dua bahasa (Indonesia / English).
 * Bahasa dipilih di Pengaturan dan tersimpan di Prefs; pemasangan lama
 * mulai dengan Indonesia, pemasangan baru mengikuti bahasa sistem.
 */
public class Strings {
    public final boolean en;

    public final String appName = "Turn On My Server";
    public final String homePhoneSuffix;
    public final String modePickerInfo;
    public final String modeSayaBtn;
    public final String modeRumahBtn;
    public final String gearDesc;
    public final String backDesc;
    public final String settingsTitle;
    public final String settingsHint;
    public final String settingsNote;
    public final String labelLanguage;
    public final String labelDeviceName;
    public final String labelTopic;
    public final String labelPass;
    public final String labelMac;
    public final String labelBroadcast;
    public final String labelServerIp;
    public final String labelSshUser;
    // v2.8: WiFi server HP Rumah + jaringan salah
    public final String labelWifiSection;
    public final String wifiExplain;
    public final String labelWifiSsid;
    public final String labelWifiPass;
    // v2.9: isi SSID otomatis + uji sambungan
    public final String btnUseCurrentWifi;
    public final String wifiCurrentHint;
    public final String wifiPermissionExplain;
    public final String wifiSsidUnreadable;
    public final String btnTestWifi;
    public final String wifiTesting;
    public final String wifiTestOk;
    public final String wifiTestFail;
    public final String wifiTestNeedSsid;
    // v2.11: daftarkan WiFi server sebagai jaringan saran sistem
    public final String btnRegisterWifi;
    public final String wifiRegisterHint;
    public final String wifiRegisterOk;
    public final String wifiRegisterDuplicate;
    public final String wifiRegisterFail;
    public final String wrongNetworkText;
    public final String logWrongNetwork;
    public final String logRejoinedWifi;
    public final String labelPairing;
    public final String pairingHint;
    public final String btnCopyPairing;
    public final String pairingCopied;
    public final String labelEnterPairing;
    public final String labelPairingSection;
    public final String pairingStepsHome;
    public final String pairingStepsSaya;
    public final String labelThisPairingCodeHome;
    public final String labelThisPairingCodeSaya;
    public final String pairingOwnCodeSayaNote;
    public final String btnMovePairing;
    public final String movePairingNote;
    public final String labelServerSection;
    public final String labelAdvanced;
    public final String advancedHint;
    public final String topicExplain;
    public final String passExplain;
    public final String btnApplyPairing;
    public final String pairingApplied;
    public final String pairingInvalid;
    public final String labelHostKeyPin;
    public final String hostKeyNone;
    public final String btnResetPin;
    public final String pinResetTitle;
    public final String pinResetMsg;
    public final String pinResetDone;
    public final String btnSave;
    public final String settingsSaved;
    public final String serviceRestarted;
    public final String btnSwitchMode;
    public final String rotationTitle;
    public final String rotationMsg;
    public final String ok;
    public final String cancel;
    public final String checkStatus;
    public final String statusInitial;
    public final String powerDesc;
    public final String stateOnline;
    public final String stateOffline;
    public final String stateChecking;
    public final String stateUnknown;
    public final String hintTapOff;
    public final String hintTapOn;
    public final String hintChecking;
    public final String hintTapCheck;
    public final String shutdownTitle;
    public final String shutdownMsg;
    public final String shutdownYes;
    public final String checkingServer;
    public final String askingHome;
    public final String sendingWake;
    public final String sendingShutdown;
    public final String connectedRunning;
    public final String serverOn;
    public final String serverOffReady;
    public final String serverOff;
    public final String notConnected;
    public final String noReply;
    public final String wakeSentWaiting;
    public final String wakeSentBooting;
    public final String shutdownSentWaiting;
    public final String notDetectedOn;
    public final String notConfirmedOff;
    public final String alreadyOn;
    public final String alreadyOff;
    public final String waitPrevious;
    public final String ntfyConnectFail;
    public final String wakeSentText;
    public final String shutdownSentText;
    public final String serviceActive;
    public final String serviceStopped;
    public final String serviceReadySub;
    public final String serviceStoppedSub;
    public final String btnStartService;
    public final String btnStopService;
    public final String batteryBtn;
    public final String batteryAlready;
    public final String batteryManual;
    public final String sshKeyLabel;
    public final String sshKeyInfo;
    public final String btnGenKey;
    public final String keyNotCreated;
    public final String btnCopyKey;
    public final String keyCopied;
    public final String genKeyTitle;
    public final String genKeyMsg;
    public final String genKeyYes;
    public final String makingKey;
    public final String keyDone;
    public final String logLabel;
    public final String logEmpty;
    public final String notifTitle;
    public final String notifText;
    public final String channelDesc;
    public final String logServiceStarted;
    public final String logServiceStopped;
    public final String logConnected;
    public final String logReconnected;
    public final String logCmdWake;
    public final String logCmdShutdown;
    public final String logShutdownSent;
    public final String logStatusOn;
    public final String logStatusOff;
    public final String logRotation;
    public final String bootStarted;
    public final String watchdogRevived;
    public final String errKeyNotCreated;
    public final String errHostKeyChanged;
    // v2.0: panduan pemasangan (wizard)
    public final String btnOpenWizard;
    public final String wizTitle;
    public final String wizWelcome;
    public final String wizBack;
    public final String wizNext;
    public final String wizSkip;
    public final String wizFinish;
    public final String wizLangTitle;
    public final String wizLangInfo;
    public final String wizModeTitle;
    public final String wizModeSayaDesc;
    public final String wizModeRumahDesc;
    public final String wizModeRequired;
    public final String wizPairTitle;
    public final String wizPairHomeInfo;
    public final String wizPairSayaInfo;
    public final String wizPairSkipTitle;
    public final String wizPairSkipMsg;
    public final String wizPairApplyFirst;
    public final String wizServerTitle;
    public final String wizServerInfo;
    public final String wizServerSameNote;
    public final String wizDeviceNameHint;
    public final String wizMacHint;
    public final String wizIpHint;
    public final String wizBroadcastHint;
    public final String wizSshUserHint;
    public final String errMacInvalid;
    public final String errIpInvalid;
    public final String errBroadcastInvalid;
    public final String wizHomeTitle;
    public final String wizBatteryTitle;
    public final String wizBatteryInfo;
    public final String wizCmd1Label;
    public final String wizCmd2Label;
    public final String wizBtnCopyCmd;
    public final String wizCmdCopied;
    public final String wizKeyFirst;
    public final String wizServiceRunning;
    public final String wizServiceNotRunning;
    public final String wizTestTitle;
    public final String wizTestSayaInfo;
    public final String wizTestHomeInfo;
    public final String wizTestOkOn;
    public final String wizTestOkOff;
    public final String wizTestFail;
    public final String wizDoneInfo;
    public final String wizHomeReady;
    public final String wizHomeNotReady;
    // v2.1: pasang kunci otomatis (tanpa terminal server)
    public final String btnAutoInstall;
    public final String autoInstallTitle;
    public final String autoInstallWarn;
    public final String autoInstallPassLabel;
    public final String autoInstallNow;
    public final String autoInstallClose;
    public final String autoStepConnecting;
    public final String autoStepConnected;
    public final String autoStepKeyInstalled;
    public final String autoStepKeyExists;
    public final String autoStepSudoInstalled;
    public final String autoStepSudoRoot;
    public final String autoStepDone;
    public final String errAutoWrongPass;
    public final String errAutoUnreachable;
    public final String errAutoSudoDenied;
    public final String errAutoInvalidUser;
    public final String errAutoEmptyPass;
    public final String manualInstallLabel;
    // v2.2: temukan server otomatis (pindai + ambil data lewat SSH)
    public final String btnFindServer;
    public final String findInfo;
    public final String findScanning;
    public final String findPickTitle;
    public final String findPickInfo;
    public final String findNone;
    public final String findManualIp;
    public final String findTitle;
    public final String findWarn;
    public final String findAlsoInstall;
    public final String findNow;
    public final String findStepFetching;
    public final String findStepFetched;
    public final String findDone;
    public final String findFilled;
    public final String errFindNoNetwork;
    public final String errFindNoData;
    public final String manualServerLabel;
    // v2.3: Langkah 5 ringkas, sub-langkah bertanda selesai, manual tertutup
    public final String wizBatteryDone;
    public final String wizKeyStepTitle;
    public final String wizKeyStepInfo;
    public final String keyInstalledDone;
    public final String btnReinstallKey;
    public final String wizServiceStepTitle;
    public final String wizServiceStepInfo;
    public final String manualKeyToggle;
    // v2.4: kode pengaturan lengkap (sekali salin-tempel, semua terisi)
    public final String setupAppliedFull;
    public final String setupCodeIncompleteNote;
    public final String wizPairHomeLater;
    public final String labelCopySetupFinal;
    public final String copySetupFinalInfo;
    public final String wizSummaryTitle;
    public final String wizSummaryInfo;
    public final String btnEditSettings;
    public final String serverIpNotSet;
    // v2.6: riwayat aktivitas (catatan lokal perintah + hasil)
    public final String historyTitle;
    public final String historyBtn;
    public final String historyDesc;
    public final String historyHint;
    public final String historyEmpty;
    public final String btnClearHistory;
    public final String clearHistoryTitle;
    public final String clearHistoryMsg;
    public final String historyCleared;
    // v2.10: keterangan jaringan HP Rumah di Riwayat Aktivitas
    public final String histNetUnknown;
    public final String histNetUnreadable;
    public final String histNetNameUnreadable;

    private Strings(boolean en) {
        this.en = en;
        if (en) {
            homePhoneSuffix = "Home Phone";
            modePickerInfo = "Choose this phone's role. You can change it any time.\n\n"
                    + "• My Phone: the phone you carry, for sending commands.\n"
                    + "• Home Phone: a spare phone at home, always on and connected "
                    + "to your home Wi-Fi, which runs the commands on your server.";
            modeSayaBtn = "My Phone (sender)";
            modeRumahBtn = "Home Phone (receiver)";
            gearDesc = "Open settings";
            backDesc = "Back without saving";
            settingsTitle = "Settings";
            settingsHint = "Changes only apply after you tap Save. "
                    + "The back button discards unsaved changes.";
            settingsNote = "Follow the order below: set up the server settings, then copy the Complete Setup Code to My Phone so everything matches in one paste.";
            labelLanguage = "Language / Bahasa";
            labelDeviceName = "Device name";
            labelTopic = "Command channel address (ntfy topic)";
            labelPass = "Secret command key (automatic)";
            labelMac = "Server MAC address";
            labelBroadcast = "Broadcast IP";
            labelServerIp = "Server IP";
            labelSshUser = "SSH user";
            labelWifiSection = "Server Wi-Fi (Home Phone)";
            wifiExplain = "If this phone drifts onto another network, the app rejoins this Wi-Fi by itself when a command arrives. Set it up once below. It is stored only on this phone and never shared in the setup code. Leave empty to keep the old behavior.";
            labelWifiSsid = "Server Wi-Fi name (SSID)";
            labelWifiPass = "Server Wi-Fi password";
            btnUseCurrentWifi = "Use Current Network";
            wifiCurrentHint = "Connect this phone to the server Wi-Fi first, then tap the button above \u2014 the name fills in by itself, nothing to type. The password still needs typing once: Android does not let apps read saved Wi-Fi passwords.";
            wifiPermissionExplain = "Android needs this permission just to read the name of the Wi-Fi this phone is connected to. It is not used for location tracking.";
            wifiSsidUnreadable = "The current Wi-Fi name could not be read. Connect this phone to the server Wi-Fi, allow the permission if asked, and make sure Location is on (older Android), then try again \u2014 or type the name manually below.";
            btnTestWifi = "Test Connection";
            wifiTesting = "Testing\u2026 Android may ask for approval once.";
            wifiTestOk = "Connection works \u2014 the Wi-Fi name and password are correct. Tap Save Settings.";
            wifiTestFail = "Could not join that Wi-Fi. Check the name and password, and that this phone is within range of the server Wi-Fi, then test again.";
            wifiTestNeedSsid = "Fill in the server Wi-Fi name first \u2014 tap Use Current Network while connected to it.";
            btnRegisterWifi = "Register Server Network";
            wifiRegisterHint = "Register this Wi-Fi with Android once, so the phone rejoins it by itself with no approval dialog when nobody is home. Android may show a notification to approve \u2014 approve it once. The system decides when to switch, so this works together with the automatic rejoin when a command arrives.";
            wifiRegisterOk = "Server network registered. If Android shows an approval notification, approve it once \u2014 after that this phone rejoins the server Wi-Fi by itself.";
            wifiRegisterDuplicate = "This server network is already registered with Android. If an approval notification is waiting, approve it once.";
            wifiRegisterFail = "Could not register the server network with Android. Check the Wi-Fi name and password, then try again.";
            wrongNetworkText = "Failed \u2014 the Home Phone is on the wrong network and could not rejoin the server Wi-Fi. Check that the server Wi-Fi name and password are filled in on the Home Phone.";
            logWrongNetwork = "Home phone is on another network segment and could not rejoin the server Wi-Fi";
            logRejoinedWifi = "Rejoined the server Wi-Fi to run the command";
            labelPairing = "Complete setup code";
            pairingHint = "Copy this code to the other phone, or paste a code from the other phone below. One paste fills in everything.";
            btnCopyPairing = "Copy Complete Setup Code";
            pairingCopied = "Complete setup code copied. Send it to your main phone and paste it there.";
            labelEnterPairing = "Paste the complete setup code";
            labelPairingSection = "Match Both Phones (Complete Setup Code)";
            pairingStepsHome = "This is the Home Phone, the source of the code. One code carries everything: the pairing plus the device name, server MAC, IP, broadcast, and SSH user.\n1) Make sure the server settings below are filled in.\n2) Tap Copy Complete Setup Code.\n3) Send the code to your main phone (My Phone), for example via a chat to yourself.\n4) On My Phone, paste the code and tap Apply — everything fills in by itself, nothing to type.\nDo not share this code with anyone.";
            pairingStepsSaya = "This is My Phone, the destination. You do not need to type any server settings here:\n1) On the Home Phone, finish its setup, then tap Copy Complete Setup Code in Settings.\n2) Send the code to this phone, for example via a chat to yourself.\n3) Paste the code below and tap Apply — the device name, server MAC, IP, broadcast, and SSH user all fill in by themselves.";
            labelThisPairingCodeHome = "Complete setup code from this Home Phone";
            labelThisPairingCodeSaya = "This phone's complete setup code (backup)";
            pairingOwnCodeSayaNote = "You normally do not copy from here — the code to use comes from the Home Phone. Copy from here only if the Home Phone has never been set up and you want it to follow this phone instead.";
            btnMovePairing = "Move setup from another phone";
            movePairingNote = "Only if you want this Home Phone to follow another phone's setup. Normally not needed.";
            labelServerSection = "Server settings";
            labelAdvanced = "Advanced settings (no need to change)";
            advancedHint = "The two fields below are created automatically by the app and carried by the complete setup code. Regular users never need to change them.";
            topicExplain = "The address of your command channel on the internet, created automatically by the app. Both phones must use the same address — the complete setup code makes them match.";
            passExplain = "This key is created automatically by the app. It is not a password you chose and you do not need to remember it. It makes sure only your phone can command the server, and the complete setup code carries it to the other phone.";
            btnApplyPairing = "Apply Code";
            pairingApplied = "Code applied. Both phones now match.";
            pairingInvalid = "That code is not valid or is damaged. Copy the whole code again from the Home Phone and paste it once more.";
            labelHostKeyPin = "SSH host key fingerprint (pinned)";
            hostKeyNone = "(none yet — pinned on first shutdown connection)";
            btnResetPin = "Reset Host Key Pin";
            pinResetTitle = "Reset host key pin?";
            pinResetMsg = "The next shutdown connection will trust and pin "
                    + "whatever host key the server presents. Only do this if "
                    + "you reinstalled the server or changed its host key.";
            pinResetDone = "Host key pin cleared.";
            btnSave = "Save Settings";
            settingsSaved = "Settings saved.";
            serviceRestarted = "Service restarted with the new settings.";
            btnSwitchMode = "Change This Phone's Mode";
            rotationTitle = "Security update: pairing required";
            rotationMsg = "For your security, this phone created a new random topic and password. The old ones were built into earlier versions and must be considered leaked.\n\nOpen Settings on this phone, copy the Complete Setup Code, and paste it on the other phone (Settings → Paste the complete setup code) so both phones match again. Commands will not work until both phones are matched.";
            ok = "OK";
            cancel = "Cancel";
            checkStatus = "Check Status";
            statusInitial = "Make sure the home phone is on and its service is active.";
            powerDesc = "Server power button";
            stateOnline = "\u25cf Online \u2014 server is on";
            stateOffline = "\u25cf Offline \u2014 server is off";
            stateChecking = "\u25cf Checking\u2026";
            stateUnknown = "\u25cf Status unknown";
            hintTapOff = "Tap to turn off";
            hintTapOn = "Tap to turn on";
            hintChecking = "Checking status\u2026";
            hintTapCheck = "Tap to check status";
            shutdownTitle = "Turn off the server?";
            shutdownMsg = "The server will shut down. It will stay off until "
                    + "you turn it on again from this app.";
            shutdownYes = "Yes, turn off";
            checkingServer = "Checking server status\u2026";
            askingHome = "Asking the home phone\u2026";
            sendingWake = "Sending turn-on command\u2026";
            sendingShutdown = "Sending turn-off command\u2026";
            connectedRunning = "Connected, server is running";
            serverOn = "Server is ON.";
            serverOffReady = "Server is off, ready to turn on";
            serverOff = "Server is OFF.";
            notConnected = "Not connected \u2014 home phone did not reply";
            noReply = "No reply from the home phone. Check that it is on, connected to Wi-Fi, and its service is active. Also make sure both phones use the same complete setup code.";
            wakeSentWaiting = "Turn-on signal sent, waiting for boot\u2026";
            wakeSentBooting = "Turn-on signal sent. Waiting for the server to boot\u2026";
            shutdownSentWaiting = "Turn-off command sent, waiting for shutdown\u2026";
            notDetectedOn = "Not connected after waiting";
            notConfirmedOff = "Shutdown not confirmed yet";
            alreadyOn = "Server is now ON.";
            alreadyOff = "Server is now OFF.";
            waitPrevious = "Wait for the previous action to finish\u2026";
            ntfyConnectFail = "could not connect to ntfy";
            wakeSentText = "Turn-on signal sent. The server is booting, wait 1-2 minutes.";
            shutdownSentText = "Turn-off command sent to the server.";
            serviceActive = "Service ACTIVE";
            serviceStopped = "Service STOPPED";
            serviceReadySub = "Ready to receive turn-on/off commands";
            serviceStoppedSub = "Commands from My Phone will not arrive";
            btnStartService = "Start Receiver Service";
            btnStopService = "Stop Service";
            batteryBtn = "Allow running continuously (battery exemption)";
            batteryAlready = "Already exempt from battery optimization.";
            batteryManual = "Open Settings > Battery and exempt Turn On My Server.";
            sshKeyLabel = "SSH key for turning off the server";
            sshKeyInfo = "Easiest way: tap Install Key Automatically below — "
                    + "the app logs in to your own server once with your "
                    + "server password and installs everything for you. "
                    + "The key will only be allowed to power the server off, "
                    + "nothing else. Without this key, the turn-off command "
                    + "will not work.";
            btnGenKey = "Create SSH Key";
            keyNotCreated = "(key not created yet)";
            btnCopyKey = "Copy Public Key";
            keyCopied = "Public key copied.";
            genKeyTitle = "Replace the SSH key?";
            genKeyMsg = "The old key will be replaced. The new public key must "
                    + "be installed on the server again; the old one stops working.";
            genKeyYes = "Yes, create new";
            makingKey = "Creating key\u2026";
            keyDone = "SSH key created. Copy the public key and install it on your server.";
            logLabel = "Activity log";
            logEmpty = "(no activity yet)";
            notifTitle = "Turn On My Server is active";
            notifText = "Home phone is ready to receive server commands";
            channelDesc = "Listening for server turn-on/off commands";
            logServiceStarted = "Service started, listening for commands\u2026";
            logServiceStopped = "Service stopped.";
            logConnected = "Connected to ntfy, waiting for commands.";
            logReconnected = "Reconnected to ntfy, waiting for commands.";
            logCmdWake = "WAKE command received, sending turn-on signal\u2026";
            logCmdShutdown = "SHUTDOWN command received, connecting via SSH\u2026";
            logShutdownSent = "Turn-off command sent to the server.";
            logStatusOn = "Status check: server ON";
            logStatusOff = "Status check: server OFF";
            logRotation = "Security update: new random topic/password created. Match both phones again with the complete setup code in Settings.";
            bootStarted = "Phone restarted, receiver service started automatically.";
            watchdogRevived = "Watchdog: receiver service was dead, restarted it.";
            errKeyNotCreated = "SSH key has not been created on the home phone";
            errHostKeyChanged = "SSH host key changed! Connection refused. "
                    + "If you reinstalled the server, reset the host key pin "
                    + "in Settings on the home phone.";
            btnOpenWizard = "Setup Guide (step by step)";
            wizTitle = "Setup Guide";
            wizWelcome = "This guide takes you from installation to connected, "
                    + "one step at a time. You can reopen it any time from Settings.";
            wizBack = "Back";
            wizNext = "Next";
            wizSkip = "Skip for now";
            wizFinish = "Finish";
            wizLangTitle = "Choose your language";
            wizLangInfo = "The app language changes right away. "
                    + "You can change it again later in Settings.";
            wizModeTitle = "What is this phone's role?";
            wizModeSayaDesc = "The phone you carry. Use it to turn the server "
                    + "on and off and check its status from anywhere.";
            wizModeRumahDesc = "A spare phone that stays at home. It must be "
                    + "connected to the same Wi-Fi as the server and always "
                    + "charging, because it receives your commands and runs "
                    + "them on the server.";
            wizModeRequired = "Choose this phone's role first.";
            wizPairTitle = "Match both phones with one code";
            wizPairHomeInfo = "Finish setting up this Home Phone first (server settings, turn-off key, receiver service). At the final step you will copy one Complete Setup Code and send it to My Phone — pasting it there fills in everything by itself, so nothing needs to be typed on My Phone.\nNever share the code with anyone else.";
            wizPairSayaInfo = "Everything comes from the Home Phone in one code — you do not type any server settings here:\n1) On the Home Phone, finish the whole guide; at its final step tap Copy Complete Setup Code.\n2) Send the code to this phone, for example via a chat to yourself.\n3) Paste the code below and tap Apply Code. The device name, server MAC, IP, broadcast, and SSH user fill in by themselves.";
            wizPairSkipTitle = "Skip pairing?";
            wizPairSkipMsg = "Without the code, commands will not work yet and you will have to type the server settings yourself on the next step. You can paste the code later from Settings.";
            wizPairApplyFirst = "Tap Apply Code first, or Skip for now.";
            wizServerTitle = "Server settings";
            wizServerInfo = "Fill in your server's addresses, or let Find Server Automatically fill them for you. On My Phone this step is normally already done by the complete setup code.";
            wizServerSameNote = "Use exactly the same values as on the Home Phone — or go back and paste the complete setup code instead of typing.";
            wizDeviceNameHint = "Any name you like, for example: Server, NAS, PC.";
            wizMacHint = "The server network card's MAC address, format "
                    + "AA:BB:CC:DD:EE:FF. Find it on the server: Linux run "
                    + "\"ip link\", Windows run \"ipconfig /all\".";
            wizIpHint = "The server's IP on your home network, for example "
                    + "192.168.1.104. A fixed IP (DHCP reservation in the "
                    + "router) is recommended so it never changes.";
            wizBroadcastHint = "Filled in automatically from the server IP "
                    + "(last number becomes 255). Normally no need to change.";
            wizSshUserHint = "The Linux user on the server used for turning "
                    + "it off, for example your login name.";
            errMacInvalid = "MAC address format is wrong. Example: AA:BB:CC:DD:EE:FF";
            errIpInvalid = "Server IP format is wrong. Example: 192.168.1.104";
            errBroadcastInvalid = "Broadcast IP format is wrong. Example: 192.168.1.255";
            wizHomeTitle = "Home Phone preparation";
            wizBatteryTitle = "Allow running continuously";
            wizBatteryInfo = "Tap the button below and allow the exemption. "
                    + "Also check in phone Settings > Apps > Turn On My Server "
                    + "> Battery: choose Unrestricted. Without this, Android "
                    + "may put the service to sleep when the screen is off.";
            wizCmd1Label = "Server command 1 — install the key (poweroff only):";
            wizCmd2Label = "Server command 2 — allow poweroff without password:";
            wizBtnCopyCmd = "Copy Command";
            wizCmdCopied = "Command copied.";
            wizKeyFirst = "Create the SSH key first; command 1 will then "
                    + "contain your public key.";
            wizServiceRunning = "\u2713 Receiver service is running.";
            wizServiceNotRunning = "Receiver service is not running yet.";
            wizTestTitle = "Test the connection";
            wizTestSayaInfo = "Tap Check Status. If the Home Phone replies, "
                    + "everything is connected and setup is complete.";
            wizTestHomeInfo = "This Home Phone waits for commands. "
                    + "Now finish the guide on My Phone and tap Check Status "
                    + "there to test the connection.";
            wizTestOkOn = "Connected! The Home Phone replied: server is ON.";
            wizTestOkOff = "Connected! The Home Phone replied: server is OFF. "
                    + "You can turn it on from the main screen.";
            wizTestFail = "No reply yet. Check: the Home Phone is on, its service is running (persistent notification), it is on the home Wi-Fi, and both phones used the same complete setup code. Then tap Check Status again.";
            wizDoneInfo = "Setup is saved. You can reopen this guide any "
                    + "time from Settings, for example after reinstalling.";
            wizHomeReady = "This Home Phone is ready to receive commands.";
            wizHomeNotReady = "The receiver service is not running yet — "
                    + "commands will not arrive until it is started.";
            btnAutoInstall = "Install Key Automatically";
            autoInstallTitle = "Install key automatically";
            autoInstallWarn = "The app will log in to your own server over "
                    + "your home network using the server username and "
                    + "password you enter below, and install the turn-off "
                    + "key for you.\n\n"
                    + "• The password is used only once for this "
                    + "installation. It is not stored and is not sent "
                    + "anywhere except to your own server.\n"
                    + "• Only do this on your own home Wi-Fi. Never on "
                    + "public Wi-Fi.\n"
                    + "• After installation the app no longer needs this "
                    + "password: the key it installs can only power the "
                    + "server off, nothing else.";
            autoInstallPassLabel = "Server password";
            autoInstallNow = "Install Now";
            autoInstallClose = "Close";
            autoStepConnecting = "Connecting to the server\u2026";
            autoStepConnected = "Connected to the server.";
            autoStepKeyInstalled = "Key installed on the server (poweroff only).";
            autoStepKeyExists = "Key was already installed on the server.";
            autoStepSudoInstalled = "Poweroff permission installed.";
            autoStepSudoRoot = "Logged in as root: no extra poweroff "
                    + "permission needed.";
            autoStepDone = "Done! The turn-off feature is ready. "
                    + "Your password was not stored.";
            errAutoWrongPass = "Wrong username or password. Check them "
                    + "and try again.";
            errAutoUnreachable = "Server cannot be reached. Make sure the "
                    + "server is on, this phone is on the same home Wi-Fi, "
                    + "and the server IP in Settings is correct.";
            errAutoSudoDenied = "The server refused the poweroff "
                    + "permission (sudo). This user may not be allowed to "
                    + "use sudo. Try a user that can sudo, or use the "
                    + "manual commands instead.";
            errAutoInvalidUser = "Username format is not valid.";
            errAutoEmptyPass = "Enter the server password first.";
            manualInstallLabel = "Manual way (alternative): create the key, "
                    + "then run the two commands on the server.";
            btnFindServer = "Find Server Automatically";
            findInfo = "Easiest way: let the app find your server on the "
                    + "home Wi-Fi and fill in the MAC, IP, and broadcast "
                    + "for you. Android does not let apps read other "
                    + "devices' MAC addresses directly, so the app reads "
                    + "them from inside the server after you log in once.";
            findScanning = "Scanning the home Wi-Fi for servers\u2026";
            findPickTitle = "Choose your server";
            findPickInfo = "These devices have SSH (port 22) open. "
                    + "Tap your server:";
            findNone = "No server found on this Wi-Fi. Make sure the "
                    + "server is on, SSH is running on it, and this phone "
                    + "is on the same home Wi-Fi. You can also type the "
                    + "server IP manually below.";
            findManualIp = "Type the server IP manually";
            findTitle = "Fetch server data automatically";
            findWarn = "The app will log in to your own server over your "
                    + "home network using the username and password you "
                    + "enter below, and read its MAC address, IP, "
                    + "broadcast address, and name to fill in the fields "
                    + "for you.\n\n"
                    + "\u2022 The password is used only once. It is not "
                    + "stored and is not sent anywhere except to your own "
                    + "server.\n"
                    + "\u2022 Only do this on your own home Wi-Fi. Never "
                    + "on public Wi-Fi.";
            findAlsoInstall = "Also install the turn-off key now "
                    + "(recommended, same one-time login)";
            findNow = "Fetch Now";
            findStepFetching = "Reading the server's addresses\u2026";
            findStepFetched = "Server data read successfully.";
            findDone = "Done! The fields are filled in. Your password "
                    + "was not stored.";
            findFilled = "Server data filled in automatically. "
                    + "Check it, then continue/save.";
            errFindNoNetwork = "This phone is not connected to a home "
                    + "Wi-Fi network, so there is nothing to scan. Connect "
                    + "to the same Wi-Fi as the server and try again.";
            errFindNoData = "Logged in, but the server's addresses could "
                    + "not be read. Fill in the fields manually instead.";
            manualServerLabel = "Manual way (alternative): type the "
                    + "addresses yourself below.";
            wizBatteryDone = "\u2713 Battery is already Unrestricted.";
            wizKeyStepTitle = "1) Install the turn-off key";
            wizKeyStepInfo = "So this phone can turn the server off. "
                    + "Tap the green button and enter your server "
                    + "username and password once \u2014 the app installs "
                    + "everything itself, no server terminal needed. "
                    + "Skip this if your server is Windows (turn-on and "
                    + "status still work).";
            keyInstalledDone = "\u2713 Key already installed";
            btnReinstallKey = "Install again";
            wizServiceStepTitle = "2) Start the receiver service";
            wizServiceStepInfo = "A persistent notification appears "
                    + "and this phone is ready to receive commands. "
                    + "Keep it charging.";
            manualKeyToggle = "Manual way (only if you know the terminal)";
            setupAppliedFull = "Complete setup code applied \u2014 device name, MAC, IP, broadcast, and SSH user are all filled in.";
            setupCodeIncompleteNote = "Note: the server settings below are not filled in yet, so this code only pairs the phones. Fill in the server settings first, then copy the code again so My Phone gets everything.";
            wizPairHomeLater = "The code is copied at the final step, after the server settings are done \u2014 just continue.";
            labelCopySetupFinal = "Copy the code for My Phone";
            copySetupFinalInfo = "This Home Phone is set up. Now copy the Complete Setup Code below, send it to your main phone (My Phone), and paste it there in this guide. Everything fills in by itself there \u2014 nothing to type. Never share the code with anyone else.";
            wizSummaryTitle = "Server settings received";
            wizSummaryInfo = "\u2713 Filled in automatically from the complete setup code. Nothing to type \u2014 just check and continue.";
            btnEditSettings = "Change manually";
            serverIpNotSet = "Server not set up yet \u2014 paste the complete setup code in Settings";
            historyTitle = "Activity History";
            historyBtn = "\u25f7 History";
            historyDesc = "Open activity history";
            historyHint = "The last 100 commands and their results, stored only on this phone. No secrets are recorded.";
            historyEmpty = "No history yet.\n\nCommands you send (or that this phone receives) will appear here with their time and result \u2014 for example when the server was turned on or off, and whether it succeeded.";
            btnClearHistory = "Clear History";
            clearHistoryTitle = "Clear history?";
            clearHistoryMsg = "All activity records on this phone will be deleted. Settings, pairing, and the SSH key are not affected.";
            historyCleared = "History cleared.";
            histNetUnknown = "Home Phone network: not known yet \u2014 it appears here after the first command reply.";
            histNetUnreadable = "Home Phone network: could not be read (not on Wi-Fi, or permission not granted yet).";
            histNetNameUnreadable = "Wi-Fi name unreadable";
        } else {
            homePhoneSuffix = "HP Rumah";
            modePickerInfo = "Pilih peran HP ini. Bisa diganti kapan saja.\n\n"
                    + "• HP Saya: HP yang kamu bawa, untuk mengirim perintah.\n"
                    + "• HP Rumah: HP cadangan di rumah, selalu menyala dan "
                    + "terhubung Wi-Fi rumah, yang menjalankan perintah ke server.";
            modeSayaBtn = "HP Saya (pengirim)";
            modeRumahBtn = "HP Rumah (penerima)";
            gearDesc = "Buka pengaturan";
            backDesc = "Kembali tanpa menyimpan";
            settingsTitle = "Pengaturan";
            settingsHint = "Perubahan hanya berlaku setelah tombol Simpan ditekan. "
                    + "Tombol kembali membatalkan perubahan yang belum disimpan.";
            settingsNote = "Ikuti urutan di bawah: atur pengaturan server, lalu salin Kode Pengaturan Lengkap ke HP Saya supaya semuanya sama dalam sekali tempel.";
            labelLanguage = "Bahasa / Language";
            labelDeviceName = "Nama perangkat";
            labelTopic = "Alamat saluran perintah (topik ntfy)";
            labelPass = "Kunci rahasia perintah (otomatis)";
            labelMac = "MAC server";
            labelBroadcast = "Broadcast IP";
            labelServerIp = "IP server";
            labelSshUser = "User SSH";
            labelWifiSection = "WiFi Server (HP Rumah)";
            wifiExplain = "Bila HP ini pindah ke jaringan lain, aplikasi menyambung kembali ke WiFi ini sendiri saat perintah datang. Atur sekali saja di bawah ini. Tersimpan hanya di HP ini dan tidak ikut kode pengaturan. Kosongkan untuk perilaku lama.";
            labelWifiSsid = "Nama WiFi server (SSID)";
            labelWifiPass = "Kata sandi WiFi server";
            btnUseCurrentWifi = "Pakai Jaringan Saat Ini";
            wifiCurrentHint = "Sambungkan HP ini ke WiFi server dulu, lalu ketuk tombol di atas \u2014 namanya terisi sendiri, tidak perlu mengetik. Kata sandinya tetap diketik sekali: Android tidak mengizinkan aplikasi membaca kata sandi WiFi tersimpan.";
            wifiPermissionExplain = "Android membutuhkan izin ini hanya untuk membaca nama WiFi yang sedang tersambung ke HP ini. Tidak dipakai melacak lokasi.";
            wifiSsidUnreadable = "Nama WiFi saat ini tidak terbaca. Sambungkan HP ini ke WiFi server, beri izin bila diminta, dan pastikan Lokasi menyala (Android lama), lalu coba lagi \u2014 atau ketik namanya manual di bawah.";
            btnTestWifi = "Uji Sambungan";
            wifiTesting = "Menguji\u2026 Android mungkin meminta persetujuan sekali.";
            wifiTestOk = "Sambungan berhasil \u2014 nama dan kata sandi WiFi benar. Ketuk Simpan Pengaturan.";
            wifiTestFail = "Tidak bisa menyambung ke WiFi itu. Periksa nama dan kata sandinya, dan pastikan HP ini dalam jangkauan WiFi server, lalu uji lagi.";
            wifiTestNeedSsid = "Isi nama WiFi server dulu \u2014 ketuk Pakai Jaringan Saat Ini selagi tersambung ke WiFi itu.";
            btnRegisterWifi = "Daftarkan Jaringan Server";
            wifiRegisterHint = "Daftarkan WiFi ini ke Android sekali saja, supaya HP menyambung kembali sendiri tanpa dialog persetujuan saat rumah kosong. Android mungkin menampilkan notifikasi persetujuan \u2014 setujui sekali. Sistem yang memutuskan kapan pindah, jadi cara ini berjalan bersama penyambungan kembali otomatis saat perintah datang.";
            wifiRegisterOk = "Jaringan server terdaftar. Bila Android menampilkan notifikasi persetujuan, setujui sekali \u2014 sesudah itu HP ini menyambung kembali ke WiFi server sendiri.";
            wifiRegisterDuplicate = "Jaringan server ini sudah terdaftar di Android. Bila ada notifikasi persetujuan yang menunggu, setujui sekali.";
            wifiRegisterFail = "Tidak bisa mendaftarkan jaringan server ke Android. Periksa nama dan kata sandi WiFi, lalu coba lagi.";
            wrongNetworkText = "Gagal \u2014 HP Rumah berada di jaringan yang salah dan tidak bisa menyambung kembali ke WiFi server. Periksa nama dan kata sandi WiFi server sudah diisi di HP Rumah.";
            logWrongNetwork = "HP rumah berada di segmen jaringan lain dan tidak bisa menyambung kembali ke WiFi server";
            logRejoinedWifi = "Menyambung kembali ke WiFi server untuk menjalankan perintah";
            labelPairing = "Kode pengaturan lengkap";
            pairingHint = "Salin kode ini ke HP satunya, atau tempel kode dari HP satunya di bawah. Sekali tempel, semua pengaturan terisi.";
            btnCopyPairing = "Salin Kode Pengaturan Lengkap";
            pairingCopied = "Kode pengaturan lengkap tersalin. Kirim ke HP utama kamu lalu tempel di sana.";
            labelEnterPairing = "Tempel kode pengaturan lengkap";
            labelPairingSection = "Samakan Kedua HP (Kode Pengaturan Lengkap)";
            pairingStepsHome = "HP ini adalah HP Rumah, sumber kodenya. Satu kode membawa semuanya: pasangan kedua HP plus nama perangkat, MAC server, IP, broadcast, dan user SSH.\n1) Pastikan pengaturan server di bawah sudah terisi.\n2) Ketuk Salin Kode Pengaturan Lengkap.\n3) Kirim kodenya ke HP utama kamu (HP Saya), misalnya lewat chat ke diri sendiri.\n4) Di HP Saya, tempel kode itu lalu ketuk Terapkan — semua pengaturan terisi sendiri, tidak ada yang perlu diketik.\nJangan bagikan kode ini ke orang lain.";
            pairingStepsSaya = "HP ini adalah HP Saya, tujuannya. Kamu tidak perlu mengetik pengaturan server apa pun di sini:\n1) Di HP Rumah, selesaikan pengaturannya, lalu ketuk Salin Kode Pengaturan Lengkap di Pengaturan.\n2) Kirim kodenya ke HP ini, misalnya lewat chat ke diri sendiri.\n3) Tempel kode itu di bawah lalu ketuk Terapkan — nama perangkat, MAC server, IP, broadcast, dan user SSH terisi sendiri semuanya.";
            labelThisPairingCodeHome = "Kode pengaturan lengkap dari HP Rumah ini";
            labelThisPairingCodeSaya = "Kode pengaturan lengkap HP ini (cadangan)";
            pairingOwnCodeSayaNote = "Biasanya tidak perlu disalin dari sini — kode yang dipakai adalah kode dari HP Rumah. Salin dari sini hanya bila HP Rumah belum pernah diatur dan kamu ingin HP Rumah mengikuti HP ini.";
            btnMovePairing = "Pindahkan pengaturan dari HP lain";
            movePairingNote = "Hanya bila kamu ingin HP Rumah ini mengikuti pengaturan HP lain. Biasanya tidak perlu.";
            labelServerSection = "Pengaturan server";
            labelAdvanced = "Pengaturan lanjutan (tidak perlu diubah)";
            advancedHint = "Dua kolom di bawah dibuat otomatis oleh aplikasi dan dibawa oleh kode pengaturan lengkap. Pengguna biasa tidak perlu mengubahnya.";
            topicExplain = "Alamat saluran perintahmu di internet, dibuat otomatis oleh aplikasi. Kedua HP harus memakai alamat yang sama — kode pengaturan lengkap yang menyamakannya.";
            passExplain = "Kunci ini dibuat otomatis oleh aplikasi, bukan kata sandi yang kamu buat dan tidak perlu diingat. Fungsinya memastikan hanya HP kamu yang bisa memberi perintah ke server. Kode pengaturan lengkap membawanya ke HP satunya.";
            btnApplyPairing = "Terapkan Kode";
            pairingApplied = "Kode diterapkan. Kedua HP sekarang sama.";
            pairingInvalid = "Kode itu tidak valid atau rusak. Salin ulang kodenya secara utuh dari HP Rumah lalu tempel lagi.";
            labelHostKeyPin = "Sidik jari host key SSH (terpin)";
            hostKeyNone = "(belum ada — dipin saat koneksi matikan pertama)";
            btnResetPin = "Reset Pin Host Key";
            pinResetTitle = "Reset pin host key?";
            pinResetMsg = "Koneksi matikan berikutnya akan mempercayai dan "
                    + "mem-pin host key apa pun yang ditunjukkan server. Lakukan "
                    + "ini hanya bila kamu memasang ulang server atau mengganti "
                    + "host key-nya.";
            pinResetDone = "Pin host key dihapus.";
            btnSave = "Simpan Pengaturan";
            settingsSaved = "Pengaturan tersimpan.";
            serviceRestarted = "Layanan dimulai ulang dengan pengaturan baru.";
            btnSwitchMode = "Ganti Mode HP Ini";
            rotationTitle = "Pembaruan keamanan: perlu pasangan ulang";
            rotationMsg = "Demi keamanan, HP ini membuat topik dan kata sandi acak baru. Yang lama tertanam di versi sebelumnya dan harus dianggap bocor.\n\nBuka Pengaturan di HP ini, salin Kode Pengaturan Lengkap, lalu tempel di HP satunya (Pengaturan → Tempel kode pengaturan lengkap) agar kedua HP sama lagi. Perintah tidak akan jalan sampai kedua HP disamakan.";
            ok = "OK";
            cancel = "Batal";
            checkStatus = "Cek Status";
            statusInitial = "Pastikan HP rumah menyala dan layanannya aktif.";
            powerDesc = "Tombol power server";
            stateOnline = "\u25cf Online \u2014 server nyala";
            stateOffline = "\u25cf Offline \u2014 server mati";
            stateChecking = "\u25cf Mengecek\u2026";
            stateUnknown = "\u25cf Status belum diketahui";
            hintTapOff = "Ketuk untuk mematikan";
            hintTapOn = "Ketuk untuk menyalakan";
            hintChecking = "Mengecek status\u2026";
            hintTapCheck = "Ketuk untuk mengecek status";
            shutdownTitle = "Matikan server?";
            shutdownMsg = "Server akan dimatikan dan tetap mati sampai "
                    + "dinyalakan lagi dari aplikasi ini.";
            shutdownYes = "Ya, matikan";
            checkingServer = "Mengecek status server\u2026";
            askingHome = "Bertanya ke HP rumah\u2026";
            sendingWake = "Mengirim perintah nyalakan\u2026";
            sendingShutdown = "Mengirim perintah matikan\u2026";
            connectedRunning = "Terhubung, server berjalan";
            serverOn = "Server NYALA.";
            serverOffReady = "Server mati, siap dinyalakan";
            serverOff = "Server MATI.";
            notConnected = "Tidak terhubung \u2014 HP rumah tidak membalas";
            noReply = "Tidak ada balasan dari HP rumah. Periksa HP rumah menyala, terhubung Wi-Fi, dan layanannya aktif. Pastikan juga kedua HP memakai kode pengaturan lengkap yang sama.";
            wakeSentWaiting = "Sinyal nyala terkirim, menunggu booting\u2026";
            wakeSentBooting = "Sinyal nyala terkirim. Menunggu server booting\u2026";
            shutdownSentWaiting = "Perintah matikan terkirim, menunggu server mati\u2026";
            notDetectedOn = "Belum terhubung setelah ditunggu";
            notConfirmedOff = "Belum terkonfirmasi mati";
            alreadyOn = "Server sudah NYALA.";
            alreadyOff = "Server sudah MATI.";
            waitPrevious = "Tunggu proses sebelumnya selesai\u2026";
            ntfyConnectFail = "tidak bisa terhubung ke ntfy";
            wakeSentText = "Sinyal nyala terkirim. Server sedang booting, tunggu 1-2 menit.";
            shutdownSentText = "Perintah matikan terkirim ke server.";
            serviceActive = "Layanan AKTIF";
            serviceStopped = "Layanan BERHENTI";
            serviceReadySub = "Siap menerima perintah nyala/mati server";
            serviceStoppedSub = "Perintah dari HP Saya tidak akan masuk";
            btnStartService = "Mulai Layanan Penerima";
            btnStopService = "Hentikan Layanan";
            batteryBtn = "Izinkan jalan terus (pengecualian hemat baterai)";
            batteryAlready = "Sudah dikecualikan dari hemat baterai.";
            batteryManual = "Buka Pengaturan > Baterai, kecualikan Turn On My Server.";
            sshKeyLabel = "Kunci SSH untuk mematikan server";
            sshKeyInfo = "Cara termudah: ketuk Pasang Kunci Otomatis di "
                    + "bawah — aplikasi masuk ke servermu sendiri sekali "
                    + "memakai kata sandi servermu dan memasang semuanya "
                    + "untukmu. Kuncinya hanya akan diizinkan mematikan "
                    + "server, tidak bisa yang lain. Tanpa kunci ini, "
                    + "perintah Matikan tidak jalan.";
            btnGenKey = "Buat Kunci SSH";
            keyNotCreated = "(kunci belum dibuat)";
            btnCopyKey = "Salin Public Key";
            keyCopied = "Public key tersalin.";
            genKeyTitle = "Ganti kunci SSH?";
            genKeyMsg = "Kunci lama akan diganti. Public key baru harus dipasang "
                    + "ulang di server, kunci lama tidak berlaku lagi.";
            genKeyYes = "Ya, buat baru";
            makingKey = "Membuat kunci\u2026";
            keyDone = "Kunci SSH jadi. Salin public key dan pasang di servermu.";
            logLabel = "Log aktivitas";
            logEmpty = "(belum ada aktivitas)";
            notifTitle = "Turn On My Server aktif";
            notifText = "HP rumah siap menerima perintah server";
            channelDesc = "Mendengarkan perintah nyala/mati server";
            logServiceStarted = "Layanan dimulai, mendengarkan perintah\u2026";
            logServiceStopped = "Layanan dihentikan.";
            logConnected = "Terhubung ke ntfy, menunggu perintah.";
            logReconnected = "Reconnect ke ntfy berhasil, menunggu perintah.";
            logCmdWake = "Perintah WAKE diterima, mengirim sinyal nyala\u2026";
            logCmdShutdown = "Perintah SHUTDOWN diterima, SSH ke server\u2026";
            logShutdownSent = "Perintah matikan terkirim ke server.";
            logStatusOn = "Cek status: server NYALA";
            logStatusOff = "Cek status: server MATI";
            logRotation = "Pembaruan keamanan: topik/kata sandi acak baru dibuat. Samakan ulang kedua HP dengan kode pengaturan lengkap di Pengaturan.";
            bootStarted = "HP restart, layanan penerima dimulai otomatis.";
            watchdogRevived = "Pengawas: layanan penerima mati, dihidupkan kembali.";
            errKeyNotCreated = "kunci SSH belum dibuat di HP rumah";
            errHostKeyChanged = "Host key SSH berubah! Koneksi ditolak. "
                    + "Bila kamu memasang ulang server, reset pin host key "
                    + "di Pengaturan HP rumah.";
            btnOpenWizard = "Panduan Pemasangan (langkah demi langkah)";
            wizTitle = "Panduan Pemasangan";
            wizWelcome = "Panduan ini menuntunmu dari awal pasang sampai "
                    + "terkoneksi, satu langkah demi satu langkah. Bisa dibuka "
                    + "lagi kapan pun dari Pengaturan.";
            wizBack = "Kembali";
            wizNext = "Lanjut";
            wizSkip = "Lewati dulu";
            wizFinish = "Selesai";
            wizLangTitle = "Pilih bahasa";
            wizLangInfo = "Bahasa aplikasi langsung berubah. "
                    + "Bisa diganti lagi nanti di Pengaturan.";
            wizModeTitle = "HP ini berperan sebagai apa?";
            wizModeSayaDesc = "HP yang kamu bawa. Dipakai menyalakan, "
                    + "mematikan, dan mengecek status server dari mana saja.";
            wizModeRumahDesc = "HP cadangan yang tinggal di rumah. Harus "
                    + "terhubung Wi-Fi yang sama dengan server dan selalu "
                    + "dicas, karena dia menerima perintahmu lalu "
                    + "menjalankannya ke server.";
            wizModeRequired = "Pilih dulu peran HP ini.";
            wizPairTitle = "Samakan kedua HP dengan satu kode";
            wizPairHomeInfo = "Selesaikan pengaturan HP Rumah ini dulu (pengaturan server, kunci matikan, layanan penerima). Di langkah terakhir kamu menyalin satu Kode Pengaturan Lengkap lalu mengirimnya ke HP Saya — menempelnya di sana mengisi semuanya sendiri, jadi di HP Saya tidak ada yang perlu diketik.\nJangan bagikan kode ini ke orang lain.";
            wizPairSayaInfo = "Semuanya datang dari HP Rumah dalam satu kode — kamu tidak mengetik pengaturan server apa pun di sini:\n1) Di HP Rumah, selesaikan panduan sampai habis; di langkah terakhirnya ketuk Salin Kode Pengaturan Lengkap.\n2) Kirim kodenya ke HP ini, misalnya lewat chat ke diri sendiri.\n3) Tempel kodenya di bawah lalu ketuk Terapkan Kode. Nama perangkat, MAC server, IP, broadcast, dan user SSH terisi sendiri semuanya.";
            wizPairSkipTitle = "Lewati pasangan?";
            wizPairSkipMsg = "Tanpa kode itu, perintah belum akan bekerja dan kamu harus mengetik pengaturan server sendiri di langkah berikutnya. Kode bisa ditempel menyusul dari Pengaturan.";
            wizPairApplyFirst = "Ketuk Terapkan Kode dulu, atau Lewati dulu.";
            wizServerTitle = "Pengaturan server";
            wizServerInfo = "Isi alamat servermu, atau biarkan Temukan Server Otomatis mengisinya untukmu. Di HP Saya langkah ini biasanya sudah selesai oleh kode pengaturan lengkap.";
            wizServerSameNote = "Pakai nilai yang persis sama dengan di HP Rumah — atau kembali dan tempel kode pengaturan lengkap saja, tanpa mengetik.";
            wizDeviceNameHint = "Nama bebas, misalnya: Server, NAS, PC.";
            wizMacHint = "MAC address kartu jaringan server, format "
                    + "AA:BB:CC:DD:EE:FF. Lihat di server: Linux jalankan "
                    + "\"ip link\", Windows jalankan \"ipconfig /all\".";
            wizIpHint = "IP server di jaringan rumah, misalnya 192.168.1.104. "
                    + "Sebaiknya IP tetap (DHCP reservation di router) supaya "
                    + "tidak berubah-ubah.";
            wizBroadcastHint = "Terisi otomatis dari IP server (angka terakhir "
                    + "jadi 255). Biasanya tidak perlu diubah.";
            wizSshUserHint = "User Linux di server untuk mematikan server, "
                    + "misalnya nama login kamu.";
            errMacInvalid = "Format MAC salah. Contoh: AA:BB:CC:DD:EE:FF";
            errIpInvalid = "Format IP server salah. Contoh: 192.168.1.104";
            errBroadcastInvalid = "Format broadcast IP salah. Contoh: 192.168.1.255";
            wizHomeTitle = "Persiapan HP Rumah";
            wizBatteryTitle = "Izinkan jalan terus";
            wizBatteryInfo = "Ketuk tombol di bawah dan izinkan pengecualiannya. "
                    + "Periksa juga di Pengaturan HP > Aplikasi > Turn On My "
                    + "Server > Baterai: pilih Tidak dibatasi. Tanpa ini, "
                    + "Android bisa menidurkan layanan saat layar mati.";
            wizCmd1Label = "Perintah server 1 — pasang kunci (hanya poweroff):";
            wizCmd2Label = "Perintah server 2 — izinkan poweroff tanpa password:";
            wizBtnCopyCmd = "Salin Perintah";
            wizCmdCopied = "Perintah tersalin.";
            wizKeyFirst = "Buat kunci SSH dulu; perintah 1 akan berisi "
                    + "public key kamu.";
            wizServiceRunning = "\u2713 Layanan penerima sedang jalan.";
            wizServiceNotRunning = "Layanan penerima belum jalan.";
            wizTestTitle = "Uji koneksi";
            wizTestSayaInfo = "Ketuk Cek Status. Bila HP Rumah membalas, "
                    + "semuanya terkoneksi dan pemasangan selesai.";
            wizTestHomeInfo = "HP Rumah ini menunggu perintah. Sekarang "
                    + "selesaikan panduan di HP Saya lalu ketuk Cek Status "
                    + "di sana untuk menguji koneksinya.";
            wizTestOkOn = "Terkoneksi! HP Rumah membalas: server NYALA.";
            wizTestOkOff = "Terkoneksi! HP Rumah membalas: server MATI. "
                    + "Kamu bisa menyalakannya dari layar utama.";
            wizTestFail = "Belum ada balasan. Periksa: HP Rumah menyala, layanannya jalan (notifikasi tetap ada), terhubung Wi-Fi rumah, dan kedua HP memakai kode pengaturan lengkap yang sama. Lalu ketuk Cek Status lagi.";
            wizDoneInfo = "Pengaturan tersimpan. Panduan ini bisa dibuka lagi "
                    + "kapan pun dari Pengaturan, misalnya setelah pasang ulang.";
            wizHomeReady = "HP Rumah ini siap menerima perintah.";
            wizHomeNotReady = "Layanan penerima belum jalan — perintah tidak "
                    + "akan masuk sampai layanan dimulai.";
            btnAutoInstall = "Pasang Kunci Otomatis";
            autoInstallTitle = "Pasang kunci otomatis";
            autoInstallWarn = "Aplikasi akan masuk ke servermu sendiri lewat "
                    + "jaringan rumah memakai nama user dan kata sandi server "
                    + "yang kamu masukkan di bawah, lalu memasang kunci "
                    + "matikan untukmu.\n\n"
                    + "• Kata sandi hanya dipakai sekali untuk pemasangan "
                    + "ini. Tidak disimpan, dan tidak dikirim ke mana pun "
                    + "selain ke servermu sendiri.\n"
                    + "• Lakukan hanya di Wi-Fi rumahmu sendiri. Jangan di "
                    + "Wi-Fi umum.\n"
                    + "• Setelah terpasang, aplikasi tidak lagi membutuhkan "
                    + "kata sandi itu: kunci yang dipasang hanya bisa "
                    + "mematikan server, tidak bisa yang lain.";
            autoInstallPassLabel = "Kata sandi server";
            autoInstallNow = "Pasang Sekarang";
            autoInstallClose = "Tutup";
            autoStepConnecting = "Menghubungi server\u2026";
            autoStepConnected = "Terhubung ke server.";
            autoStepKeyInstalled = "Kunci terpasang di server (hanya poweroff).";
            autoStepKeyExists = "Kunci sudah terpasang sebelumnya di server.";
            autoStepSudoInstalled = "Izin poweroff terpasang.";
            autoStepSudoRoot = "Masuk sebagai root: izin poweroff tambahan "
                    + "tidak perlu.";
            autoStepDone = "Selesai! Fitur matikan server siap dipakai. "
                    + "Kata sandimu tidak disimpan.";
            errAutoWrongPass = "Nama user atau kata sandi salah. Periksa "
                    + "lagi lalu coba lagi.";
            errAutoUnreachable = "Server tidak terjangkau. Pastikan server "
                    + "menyala, HP ini terhubung Wi-Fi rumah yang sama, dan "
                    + "IP server di Pengaturan sudah benar.";
            errAutoSudoDenied = "Server menolak izin poweroff (sudo). User "
                    + "ini mungkin tidak diizinkan memakai sudo. Coba user "
                    + "yang bisa sudo, atau pakai perintah manual sebagai "
                    + "alternatif.";
            errAutoInvalidUser = "Format nama user tidak valid.";
            errAutoEmptyPass = "Masukkan kata sandi server dulu.";
            manualInstallLabel = "Cara manual (alternatif): buat kunci, lalu "
                    + "jalankan dua perintah di server.";
            btnFindServer = "Temukan Server Otomatis";
            findInfo = "Cara termudah: biarkan aplikasi menemukan servermu "
                    + "di Wi-Fi rumah dan mengisi MAC, IP, dan broadcast "
                    + "untukmu. Android tidak mengizinkan aplikasi membaca "
                    + "MAC perangkat lain secara langsung, jadi aplikasi "
                    + "membacanya dari dalam server setelah kamu masuk "
                    + "sekali.";
            findScanning = "Memindai Wi-Fi rumah mencari server\u2026";
            findPickTitle = "Pilih servermu";
            findPickInfo = "Perangkat ini SSH-nya (port 22) terbuka. "
                    + "Ketuk servermu:";
            findNone = "Tidak ada server ditemukan di Wi-Fi ini. Pastikan "
                    + "server menyala, SSH di server berjalan, dan HP ini "
                    + "terhubung Wi-Fi rumah yang sama. Kamu juga bisa "
                    + "mengetik IP server manual di bawah.";
            findManualIp = "Ketik IP server manual";
            findTitle = "Ambil data server otomatis";
            findWarn = "Aplikasi akan masuk ke servermu sendiri lewat "
                    + "jaringan rumah memakai nama user dan kata sandi yang "
                    + "kamu masukkan di bawah, lalu membaca MAC address, IP, "
                    + "alamat broadcast, dan nama server untuk mengisi "
                    + "kolom-kolomnya untukmu.\n\n"
                    + "\u2022 Kata sandi hanya dipakai sekali. Tidak "
                    + "disimpan, dan tidak dikirim ke mana pun selain ke "
                    + "servermu sendiri.\n"
                    + "\u2022 Lakukan hanya di Wi-Fi rumahmu sendiri. "
                    + "Jangan di Wi-Fi umum.";
            findAlsoInstall = "Sekalian pasang kunci matikan sekarang "
                    + "(disarankan, sekali masuk kata sandi)";
            findNow = "Ambil Sekarang";
            findStepFetching = "Membaca alamat-alamat server\u2026";
            findStepFetched = "Data server berhasil dibaca.";
            findDone = "Selesai! Kolom-kolom sudah terisi. Kata sandimu "
                    + "tidak disimpan.";
            findFilled = "Data server terisi otomatis. Periksa, lalu "
                    + "lanjutkan/simpan.";
            errFindNoNetwork = "HP ini tidak terhubung ke Wi-Fi rumah, "
                    + "jadi tidak ada yang bisa dipindai. Hubungkan ke "
                    + "Wi-Fi yang sama dengan server lalu coba lagi.";
            errFindNoData = "Berhasil masuk, tetapi alamat server tidak "
                    + "bisa dibaca. Isi kolom-kolomnya manual saja.";
            manualServerLabel = "Cara manual (alternatif): ketik sendiri "
                    + "alamat-alamatnya di bawah.";
            wizBatteryDone = "\u2713 Baterai sudah Tidak dibatasi.";
            wizKeyStepTitle = "1) Pasang kunci matikan";
            wizKeyStepInfo = "Supaya HP ini bisa mematikan server. "
                    + "Ketuk tombol hijau, masukkan nama user dan kata "
                    + "sandi servermu sekali \u2014 aplikasi memasang "
                    + "semuanya sendiri, tanpa terminal server. Lewati "
                    + "bila servermu Windows (nyalakan dan cek status "
                    + "tetap jalan).";
            keyInstalledDone = "\u2713 Kunci sudah terpasang";
            btnReinstallKey = "Pasang ulang";
            wizServiceStepTitle = "2) Mulai layanan penerima";
            wizServiceStepInfo = "Notifikasi tetap akan muncul dan HP "
                    + "ini siap menerima perintah. Selalu dicas ya.";
            manualKeyToggle = "Cara manual (hanya untuk yang paham terminal)";
            setupAppliedFull = "Kode pengaturan lengkap diterapkan \u2014 nama perangkat, MAC, IP, broadcast, dan user SSH terisi semuanya.";
            setupCodeIncompleteNote = "Catatan: pengaturan server di bawah belum terisi, jadi kode ini baru menyamakan pasangan kedua HP. Isi pengaturan server dulu, lalu salin kodenya lagi supaya HP Saya menerima semuanya.";
            wizPairHomeLater = "Kodenya disalin di langkah terakhir, setelah pengaturan server selesai \u2014 lanjut saja.";
            labelCopySetupFinal = "Salin kode untuk HP Saya";
            copySetupFinalInfo = "HP Rumah ini sudah diatur. Sekarang salin Kode Pengaturan Lengkap di bawah, kirim ke HP utama kamu (HP Saya), lalu tempel di sana pada panduan ini. Semuanya terisi sendiri di sana \u2014 tidak ada yang perlu diketik. Jangan bagikan kode ini ke orang lain.";
            wizSummaryTitle = "Pengaturan server diterima";
            wizSummaryInfo = "\u2713 Terisi otomatis dari kode pengaturan lengkap. Tidak ada yang perlu diketik \u2014 periksa saja lalu lanjut.";
            btnEditSettings = "Ubah manual";
            serverIpNotSet = "Server belum diatur \u2014 tempel kode pengaturan lengkap di Pengaturan";
            historyTitle = "Riwayat Aktivitas";
            historyBtn = "\u25f7 Riwayat";
            historyDesc = "Buka riwayat aktivitas";
            historyHint = "100 perintah terakhir beserta hasilnya, tersimpan hanya di HP ini. Tidak ada rahasia yang dicatat.";
            historyEmpty = "Belum ada riwayat.\n\nPerintah yang kamu kirim (atau yang diterima HP ini) akan muncul di sini beserta waktu dan hasilnya \u2014 misalnya kapan server dinyalakan atau dimatikan, dan berhasil atau gagal.";
            btnClearHistory = "Hapus Riwayat";
            clearHistoryTitle = "Hapus riwayat?";
            clearHistoryMsg = "Semua catatan aktivitas di HP ini akan dihapus. Pengaturan, pasangan, dan kunci SSH tidak terpengaruh.";
            historyCleared = "Riwayat dihapus.";
            histNetUnknown = "Jaringan HP Rumah: belum diketahui \u2014 muncul di sini setelah balasan perintah pertama.";
            histNetUnreadable = "Jaringan HP Rumah: tidak terbaca (tidak tersambung WiFi, atau izin belum diberikan).";
            histNetNameUnreadable = "nama WiFi tidak terbaca";
        }
    }

    public static Strings of(Context ctx) {
        return new Strings("en".equals(new Prefs(ctx).language()));
    }

    /** Teks petunjuk samar di kolom kosong, jelas hanya contoh. */
    public String wifiSsidFilled(String ssid) {
        return en ? "Server Wi-Fi name filled in: " + ssid
                + ". Now type its password once and tap Test Connection."
                : "Nama WiFi server terisi: " + ssid
                + ". Sekarang ketik kata sandinya sekali lalu ketuk Uji Sambungan.";
    }

    public String exampleHint(String example) {
        return en ? "Example: " + example : "Contoh: " + example;
    }

    public String findCandidate(String ip, String hostname) {
        return hostname == null || hostname.isEmpty()
                ? ip : ip + "  (" + hostname + ")";
    }

    public String fail(String msg) {
        return (en ? "Failed: " : "Gagal: ") + msg;
    }

    public String pollWaitingOn(int attempt) {
        return en ? "Waiting for the server to boot\u2026 attempt " + attempt + " of 6"
                  : "Menunggu server booting\u2026 percobaan " + attempt + " dari 6";
    }

    public String pollWaitingOff(int attempt) {
        return en ? "Waiting for the server to shut down\u2026 attempt " + attempt + " of 6"
                  : "Menunggu server mati\u2026 percobaan " + attempt + " dari 6";
    }

    public String notDetectedOnText() {
        return en ? "The server was not detected as on yet. It may still be "
                        + "booting or the turn-on signal did not arrive \u2014 try "
                        + "Check Status again shortly, or turn it on once more."
                  : "Server belum terdeteksi nyala. Mungkin masih booting "
                        + "atau sinyal nyala tidak sampai \u2014 coba Cek Status lagi "
                        + "sebentar, atau Nyalakan sekali lagi.";
    }

    public String notConfirmedOffText() {
        return en ? "The server shutdown is not confirmed yet. "
                        + "Try Check Status again shortly."
                  : "Server belum terkonfirmasi mati. Coba Cek Status "
                        + "lagi sebentar.";
    }

    public String shutdownFail(String reason) {
        return (en ? "Could not turn off: " : "Gagal mematikan: ") + reason;
    }

    public String wakeFail(String reason) {
        return (en ? "Could not send the turn-on signal: "
                   : "Gagal mengirim sinyal nyala: ") + reason;
    }

    public String replyFromHome(String reply) {
        return (en ? "Reply from home phone: " : "Balasan HP rumah: ") + reply;
    }

    public String keyFail(String msg) {
        return (en ? "Could not create the key: " : "Gagal membuat kunci: ") + msg;
    }

    public String logConnLost(String err) {
        return en ? "ntfy connection lost (" + err + "), reconnecting\u2026"
                  : "Koneksi ntfy putus (" + err + "), reconnect\u2026";
    }

    public String logPollFound(int n) {
        return en ? "Backup polling found " + n + " missed command(s), processing."
                  : "Polling cadangan menemukan " + n + " perintah terlewat, diproses.";
    }

    public String logPollFail(String err) {
        return en ? "Backup polling failed (" + err + ")."
                  : "Polling cadangan gagal (" + err + ").";
    }

    public String logWakeSent(String mac) {
        return en ? "Wake-on-LAN signal sent to " + mac
                  : "Sinyal Wake-on-LAN terkirim ke " + mac;
    }

    public String logWakeFail(String err) {
        return en ? "Could not send Wake-on-LAN: " + err
                  : "Gagal kirim Wake-on-LAN: " + err;
    }

    public String logShutdownFail(String err) {
        return en ? "SSH shutdown failed: " + err
                  : "Gagal SSH shutdown: " + err;
    }

    public String logUnknownCmd(String cmd) {
        String shown = cmd.length() > 40 ? cmd.substring(0, 40) + "\u2026" : cmd;
        return en ? "Unknown command ignored: " + shown
                  : "Perintah tidak dikenal diabaikan: " + shown;
    }

    public String logReplyFail(String err) {
        return en ? "Could not send the reply: " + err
                  : "Gagal mengirim balasan: " + err;
    }

    public String bootFail(String err) {
        return en ? "Could not start the service automatically after restart: "
                        + err + " \u2014 open the app and tap Start Service."
                  : "Gagal memulai layanan otomatis setelah restart: " + err
                        + " \u2014 buka aplikasi dan tekan Mulai Layanan.";
    }

    public String watchdogFail(String err) {
        return en ? "Watchdog: could not restart the service (" + err
                        + ") \u2014 open the app and tap Start Service."
                  : "Pengawas: gagal menghidupkan layanan (" + err
                        + ") \u2014 buka aplikasi dan tekan Mulai Layanan.";
    }

    public String errMacFormat(String mac) {
        return en ? "Invalid MAC format: " + mac : "Format MAC salah: " + mac;
    }

    public String wizStepOf(int step, int total) {
        return en ? "Step " + step + " of " + total
                  : "Langkah " + step + " dari " + total;
    }

    public String errFieldEmpty(String fieldLabel) {
        return en ? fieldLabel + " must not be empty."
                  : fieldLabel + " tidak boleh kosong.";
    }

    /** Nama perintah riwayat dalam bahasa terpilih. */
    public String histCommand(String command) {
        if ("WAKE".equals(command)) return en ? "Turn On" : "Nyalakan";
        if ("SHUTDOWN".equals(command)) return en ? "Turn Off" : "Matikan";
        if ("STATUS".equals(command)) return en ? "Check Status" : "Cek Status";
        return en ? "Unknown command" : "Perintah tidak dikenal";
    }

    /** Arah catatan riwayat dalam bahasa terpilih. */
    public String histDirection(String direction) {
        if (ActivityLog.SENT.equals(direction)) {
            return en ? "sent from this phone" : "terkirim dari HP ini";
        }
        if (ActivityLog.RECEIVED.equals(direction)) {
            return en ? "received by this phone" : "diterima HP ini";
        }
        return en ? "rejected by this phone" : "ditolak HP ini";
    }

    /** Hasil catatan riwayat dalam bahasa terpilih. */
    public String histResult(String result) {
        if (result == null) result = "";
        boolean replyFail = result.endsWith("_REPLY_FAIL");
        String base = replyFail
                ? result.substring(0, result.length() - "_REPLY_FAIL".length())
                : result;
        String text;
        if ("STATUS_ON".equals(base)) {
            text = en ? "Server is ON" : "Server NYALA";
        } else if ("STATUS_OFF".equals(base)) {
            text = en ? "Server is OFF" : "Server MATI";
        } else if ("WAKE_ON".equals(base)) {
            text = en ? "Succeeded \u2014 server is ON"
                      : "Berhasil \u2014 server NYALA";
        } else if ("WAKE_UNCONFIRMED".equals(base)) {
            text = en ? "Wake packet sent, server not confirmed ON yet"
                      : "Paket bangun terkirim, server belum terkonfirmasi NYALA";
        } else if ("WAKE_SENT".equals(base)) {
            text = en ? "Wake packet sent" : "Paket bangun terkirim";
        } else if (base.endsWith("_FAIL_WRONG_NETWORK")) {
            text = en ? "Failed \u2014 Home Phone on the wrong network"
                      : "Gagal \u2014 HP Rumah di jaringan yang salah";
        } else if ("WAKE_FAIL".equals(base)) {
            text = en ? "Failed to send the wake packet"
                      : "Gagal mengirim paket bangun";
        } else if ("SHUTDOWN_OFF".equals(base)) {
            text = en ? "Succeeded \u2014 server is OFF"
                      : "Berhasil \u2014 server MATI";
        } else if ("SHUTDOWN_UNCONFIRMED".equals(base)) {
            text = en ? "Shutdown sent, server not confirmed OFF yet"
                      : "Perintah matikan terkirim, server belum terkonfirmasi MATI";
        } else if ("SHUTDOWN_SENT".equals(base)) {
            text = en ? "Shutdown command run" : "Perintah matikan dijalankan";
        } else if ("SHUTDOWN_FAIL".equals(base)) {
            text = en ? "Failed to run shutdown" : "Gagal menjalankan perintah matikan";
        } else if ("NO_REPLY".equals(base)) {
            text = en ? "No reply from the Home Phone"
                      : "Tidak ada balasan dari HP Rumah";
        } else if ("REJECTED".equals(base)) {
            text = en ? "Rejected \u2014 invalid signature"
                      : "Ditolak \u2014 tanda tangan tidak sah";
        } else if ("UNKNOWN_COMMAND".equals(base)) {
            text = en ? "Rejected \u2014 unknown command"
                      : "Ditolak \u2014 perintah tidak dikenal";
        } else if ("ERROR".equals(base)) {
            text = en ? "Failed \u2014 could not send"
                      : "Gagal \u2014 tidak bisa mengirim";
        } else {
            text = en ? "Unexpected reply" : "Balasan tidak dikenal";
        }
        if (replyFail) {
            text += en ? ", but the reply could not be sent"
                       : ", tetapi balasan gagal dikirim";
        }
        return text;
    }

    /**
     * Keterangan jaringan HP Rumah di pojok atas Riwayat (v2.10),
     * mis. "Jaringan HP Rumah: C Komputer \u00b7 192.168.101.x \u2014
     * satu segmen dengan server". lastKnown=true di HP Saya (dari
     * balasan terakhir), false di HP Rumah (jaringan HP ini sendiri).
     */
    public String histNetHeader(String ssid, String segment,
                                Boolean sameSegment, boolean lastKnown) {
        String name = ssid != null && !ssid.trim().isEmpty()
                ? ssid.trim() : histNetNameUnreadable;
        StringBuilder sb = new StringBuilder(en
                ? "Home Phone network" : "Jaringan HP Rumah");
        if (lastKnown) {
            sb.append(en ? " (last known)" : " (terakhir diketahui)");
        }
        sb.append(": ").append(name);
        if (segment != null && !segment.trim().isEmpty()) {
            sb.append(" \u00b7 ").append(segment.trim());
        }
        if (sameSegment != null) {
            sb.append(" \u2014 ").append(sameSegment
                    ? (en ? "same segment as the server"
                          : "satu segmen dengan server")
                    : (en ? "different segment from the server"
                          : "beda segmen dari server"));
        }
        return sb.toString();
    }

    /**
     * Baris kecil di bawah hasil perintah (v2.10): jaringan HP Rumah
     * saat perintah datang + penyambungan kembali bila terjadi.
     * Null bila tidak ada info jaringan sama sekali.
     */
    public String histNetDetail(String ssid, String segment,
                                String rejoinedSsid) {
        boolean hasSsid = ssid != null && !ssid.trim().isEmpty();
        boolean hasSeg = segment != null && !segment.trim().isEmpty();
        boolean hasRejoin = rejoinedSsid != null
                && !rejoinedSsid.trim().isEmpty();
        if (!hasSsid && !hasSeg && !hasRejoin) return null;
        StringBuilder sb = new StringBuilder(en
                ? "Home Phone was on " : "HP Rumah di jaringan ");
        sb.append(hasSsid ? ssid.trim() : histNetNameUnreadable);
        if (hasSeg) sb.append(" (").append(segment.trim()).append(")");
        if (hasRejoin) {
            sb.append(en ? ", rejoined " : ", menyambung kembali ke ")
              .append(rejoinedSsid.trim());
        }
        return sb.toString();
    }
}
