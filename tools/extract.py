from pathlib import Path
from zipfile import ZipFile

PROJECT_DIRECTORY = Path(__file__).resolve().parent.parent
SAMPLE_ZIP = "small-and-pretty-budapest.zip"

with ZipFile(PROJECT_DIRECTORY / "sample-data" / SAMPLE_ZIP) as archive:
    archive.extractall(PROJECT_DIRECTORY)
