from http.server import BaseHTTPRequestHandler
from http.server import ThreadingHTTPServer
import json
import hmac
from datetime import datetime

HOST = "127.0.0.1"
PORT = 8080

# ParcelPilot Authentication Server
# Demo accounts for academic and testing purposes only.
# These credentials are publicly available.
# Do not use this authentication system in production.

DRIVERS = {
    "mujtaba": "Pilot@001",
    "sam": "Pilot@002",
    "alex": "Pilot@003",
    "daniel": "Pilot@004"
}


class ParcelPilotServer(BaseHTTPRequestHandler):

    def send_json(self, data, status=200):

        response = json.dumps(data).encode("utf-8")

        self.send_response(status)
        self.send_header(
            "Content-Type",
            "application/json"
        )
        self.send_header(
            "Content-Length",
            str(len(response))
        )
        self.end_headers()
        self.wfile.write(response)

    def do_GET(self):

        if self.path == "/health":

            self.send_json({
                "service": "ParcelPilot Authentication",
                "status": "online",
                "version": "1.0.0"
            })

        else:

            self.send_json({
                "error": "Endpoint not found"
            }, 404)

    def do_POST(self):

        if self.path != "/login":

            self.send_json({
                "error": "Endpoint not found"
            }, 404)

            return

        try:

            length = int(
                self.headers.get("Content-Length", 0)
            )

            if length <= 0 or length > 4096:

                self.send_json(False, 400)
                return

            body = self.rfile.read(length)

            data = json.loads(body.decode("utf-8"))

            username = str(
                data.get("username", "")
            ).strip().lower()

            password = str(
                data.get("password", "")
            )

            expected = DRIVERS.get(username)

            # Validate the supplied credentials.
            # Return a Boolean authentication result.

            authenticated = (
                    expected is not None
                    and hmac.compare_digest(
                password.encode("utf-8"),
                expected.encode("utf-8")
            )
            )

            timestamp = datetime.now().strftime(
                "%Y-%m-%d %H:%M:%S"
            )

            result = (
                "SUCCESS"
                if authenticated
                else "FAILED"
            )

            # Log authentication results without
            # exposing usernames or passwords.

            print(
                f"[{timestamp}] "
                f"Authentication: {result}"
            )

            self.send_json(authenticated)

        except Exception:

            self.send_json(False, 400)


if __name__ == "__main__":

    server = ThreadingHTTPServer(
        (HOST, PORT),
        ParcelPilotServer
    )

    print("=" * 50)
    print("PARCELPILOT AUTHENTICATION SERVER")
    print("=" * 50)
    print(f"Server: http://{HOST}:{PORT}")
    print(f"Registered drivers: {len(DRIVERS)}")
    print("Status: ONLINE")
    print("=" * 50)

    try:

        server.serve_forever()

    except KeyboardInterrupt:

        print("\nParcelPilot server stopped.")

    finally:

        server.server_close()
