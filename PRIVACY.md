# Privacy and data flow

## Standard build

- Precise location permission is requested to derive speed with the Google Play services fused location provider. The app does not request background location permission or store routes or GPS coordinates in ride records. The platform and Google Play services have their own location settings and data practices.
- Ride summaries and app settings are stored in app-private SharedPreferences. Summary fields include ride identifier, start/end timestamps, duration, distance, average/max speed, title and note. They may reveal personal information, even without a route. Local deletion is available; local storage is not claimed to be separately encrypted by the app.
- A custom background is selected through Android's document picker. The app retains the selected URI permission; it does not upload the image.
- Android automatic backup is disabled and the app excludes preferences from backup and device transfer. Exports are created in a limited cache directory and are shared only via Android's share sheet. Recipients can retain copies.
- No analytics or advertising SDK is explicitly declared by this project.
- The NEST84 website is opened in an external browser only when the user taps its link.

## Optional online weather

Default: off. Enabling this feature allows requests to the Open-Meteo HTTPS API while a GPS reading is active. Latitude and longitude are rounded to 0.01 degrees, not anonymized. The API also receives connection metadata such as IP address. Disable the setting to stop the app's weather requests. See [Open-Meteo](https://open-meteo.com/) for the provider's service terms and privacy details.

## Optional ride sync

No default endpoint or token. Only builds with an explicitly configured HTTPS origin expose the manual sync settings. A 64-character hexadecimal bearer token is kept in memory for the session, not persisted; disabling sync clears it. After enabling sync and supplying a token, the user must explicitly press the send button to send all unsynced summaries. The client posts the above summary fields to `device-api.php?action=ride`; no raw coordinates or route are included. Redirects are disabled for the sync client. Sync status is stored locally.

The remote operator must implement and independently audit authentication, authorization, token issuance/revocation, access controls, retention and deletion. Deleting a ride on the phone does not delete a previously uploaded copy on a remote server. Never include a production secret in a build, issue, or log. The public project does not ship a server and makes no claim that any existing server is secure.
