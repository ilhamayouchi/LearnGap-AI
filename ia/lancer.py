from pathlib import Path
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
    try:
        attendre_service(service)
        java = sys.argv[1] if len(sys.argv) > 1 else "java"
        sys.exit(subprocess.call([java, "-jar", str(projet / "learngap-api.jar")], cwd=projet))
    except KeyboardInterrupt:
        pass
    except RuntimeError as erreur:
        sys.exit(str(erreur))
    finally:
        service.terminate()
        service.wait()
