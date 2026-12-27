# Run v0.3
1. Server (PC on the same Wi-Fi as the phone):
   cd backend && pip install -r requirements.txt
   CLIMB_API_KEY=choose-a-key uvicorn app.main:app --host 0.0.0.0 --port 8000
   Windows PowerShell: set $env:CLIMB_API_KEY="choose-a-key" first, then run the uvicorn line.
2. APK: put this folder in a GitHub repository, open Actions > build, download climb-coach-apk.
   Or open android/ in Android Studio and run it.
3. In the app enter http://<PC address>:8000 and the key, then Start observing.
4. Expand the panel: set your side, then tap each Icon as it is banned or picked ("By: us/them").
