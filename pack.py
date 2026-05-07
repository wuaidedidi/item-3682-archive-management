import os
import zipfile

PROJECT_DIR = os.path.dirname(os.path.abspath(__file__))
PROJECT_NAME = os.path.basename(PROJECT_DIR)
OUTPUT_DIR = os.path.join(os.path.dirname(PROJECT_DIR), "交付产物")
OUTPUT_ZIP = os.path.join(OUTPUT_DIR, f"{PROJECT_NAME}.zip")

EXCLUDE_DIRS = {
    "node_modules", ".idea", "target", "venv", "__pycache__",
    ".playwright-mcp", "docs", ".omc", ".windsurf", ".agent",
    "dist", ".vscode", ".settings",
}

EXCLUDE_FILES = {
    "result.md", "rule.md", "nul", "pack.py",
    "项目轨迹.md", "轨迹.md", "CLAUDE.md",
}

EXCLUDE_EXTENSIONS = {
    ".log", ".tmp", ".bak", ".swp", ".pyc",
}

os.makedirs(OUTPUT_DIR, exist_ok=True)

file_count = 0
with zipfile.ZipFile(OUTPUT_ZIP, "w", zipfile.ZIP_DEFLATED) as zf:
    for root, dirs, files in os.walk(PROJECT_DIR):
        dirs[:] = [d for d in dirs if d not in EXCLUDE_DIRS]

        for f in files:
            if f.lower() in {x.lower() for x in EXCLUDE_FILES}:
                continue
            if os.path.splitext(f)[1].lower() in EXCLUDE_EXTENSIONS:
                continue

            full_path = os.path.join(root, f)
            arc_name = os.path.join(PROJECT_NAME, os.path.relpath(full_path, PROJECT_DIR))
            zf.write(full_path, arc_name)
            file_count += 1

size_kb = os.path.getsize(OUTPUT_ZIP) / 1024
print(f"打包完成: {OUTPUT_ZIP}")
print(f"包含文件: {file_count} 个")
print(f"压缩大小: {size_kb:.1f} KB")
