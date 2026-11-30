use std::{env, fs, path::Path};

fn main() {
    embed_locales();
    tauri_build::build()
}

/// Embute no executável todos os `locales/*.json` da raiz. Um idioma novo é só
/// mais um arquivo na pasta: não existe lista de idiomas para manter.
fn embed_locales() {
    let dir = Path::new(env!("CARGO_MANIFEST_DIR")).join("..").join("locales");
    println!("cargo:rerun-if-changed={}", dir.display());

    let mut entries: Vec<(String, String)> = fs::read_dir(&dir)
        .expect("pasta locales/ não encontrada")
        .filter_map(|entry| entry.ok())
        .map(|entry| entry.path())
        .filter(|path| path.extension().is_some_and(|ext| ext == "json"))
        .map(|path| {
            println!("cargo:rerun-if-changed={}", path.display());
            let code = path.file_stem().unwrap().to_string_lossy().to_string();
            let full = fs::canonicalize(&path).unwrap();
            (code, full.to_string_lossy().trim_start_matches(r"\\?\").to_string())
        })
        .collect();
    entries.sort();

    let mut code = String::from("pub static LOCALES: &[(&str, &str)] = &[\n");
    for (name, path) in entries {
        code.push_str(&format!("    ({name:?}, include_str!({path:?})),\n"));
    }
    code.push_str("];\n");

    let out = Path::new(&env::var("OUT_DIR").unwrap()).join("locales.rs");
    fs::write(out, code).unwrap();
}
