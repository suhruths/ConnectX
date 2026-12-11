# ConnectX LAN setup

Use this only between computers on the same trusted private Wi-Fi or LAN. Do not port-forward ConnectX to the public internet; this learning app does not encrypt messages.

## Host computer

1. Install Java 21 and Maven 3.9+.
2. From the ConnectX project folder, build the shaded JAR with `mvn package`.
3. Open PowerShell as Administrator and allow TCP 5158 only from the local subnet on the Private profile:

   ```powershell
   New-NetFirewallRule -DisplayName "ConnectX TCP 5158 (Private LAN)" -Direction Inbound -Action Allow -Protocol TCP -LocalPort 5158 -RemoteAddress LocalSubnet -Profile Private
   ```

4. Run `scripts/start-lan-server.bat` and leave its window open.
5. Run `ipconfig` and tell the other person the host's Wi-Fi IPv4 address and port `5158`. Do not use `127.0.0.1`; that address refers to each computer itself.

## Other computer

Install Java 21 and Maven 3.9+, get the ConnectX project, and run `mvn package` in its folder. Then run `scripts/join-lan-chat.bat` and enter the host's Wi-Fi IPv4 address when prompted. Create separate accounts in the client to chat.

Both computers must be on the same trusted LAN. If the connection fails, confirm the host network is marked Private, the firewall rule exists, and the router does not isolate Wi-Fi clients.
