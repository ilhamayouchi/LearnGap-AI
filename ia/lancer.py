from pathlib import Path
import os
import signal
import subprocess
import sys
import time
from urllib.error import URLError
from urllib.request import urlopen


def attendre_service(service):
    for _ in range(50):
        if service.poll() is not None:
            raise RuntimeError("Le service Python s'est arrêté au démarrage.")
        try:
            with urlopen("http://127.0.0.1:8091/sante", timeout=0.5):
                return
        except (URLError, TimeoutError):
            time.sleep(0.2)
    raise RuntimeError("Le service Python ne répond pas sur le port 8091.")


if __name__ == "__main__":
    projet = Path(__file__).resolve().parent.parent
    service = subprocess.Popen([sys.executable, str(projet / "ia/service.py")])
    application = None

    def arreter(_signal, _frame):
        if application is not None:
            application.terminate()
        else:
            raise KeyboardInterrupt

    signal.signal(signal.SIGTERM, arreter)
    try:
        attendre_service(service)
        java = sys.argv[1] if len(sys.argv) > 1 else "java"
        commande = [java, "-jar", str(projet / "learngap-api.jar")]
        if os.environ.get("PORT"):
            commande.append("--server.port=" + os.environ["PORT"])
        application = subprocess.Popen(commande, cwd=projet)
        sys.exit(application.wait())
    except KeyboardInterrupt:
        if application is not None and application.poll() is None:
            application.terminate()
            application.wait()
    except RuntimeError as erreur:
        sys.exit(str(erreur))
    finally:
        if service.poll() is None:
            service.terminate()
            service.wait()
