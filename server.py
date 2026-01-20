import http.server
import socketserver
import os

PORT = 8080
DIRECTORY = "presenter/build/zipline/Production"

class Handler(http.server.SimpleHTTPRequestHandler):
    def __init__(self, *args, **kwargs):
        super().__init__(*args, directory=DIRECTORY, **kwargs)

# Ensure directory exists or warn
if not os.path.exists(DIRECTORY):
    print(f"Warning: Directory {DIRECTORY} does not exist yet. Run Gradle build first.")
    
    # Fallback to root for debugging if specific path missing, 
    # but strictly we want to serve the JS from the build output.
    # We will assume the user runs this from the project root.

print(f"Serving at port {PORT}")
with socketserver.TCPServer(("", PORT), Handler) as httpd:
    httpd.serve_forever()
