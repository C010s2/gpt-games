from pathlib import Path
from wasmtime import wat2wasm, Module, Engine
import os
os.chdir(Path(__file__).resolve().parent)
blob=bytes(wat2wasm(Path("contact.wat").read_text(encoding="utf-8-sig")))
Module.validate(Engine(),blob)
Path("contact.wasm").write_bytes(blob)
print(len(blob),'bytes')
