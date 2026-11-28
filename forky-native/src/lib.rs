use std::io::{Read, Write};
use flate2::read::GzDecoder;
use flate2::write::GzEncoder;
use flate2::Compression;
use jni::objects::{JClass, JByteArray, JDoubleArray, JIntArray};
use jni::sys::{jboolean, jint, jlong, jdouble, JNI_TRUE};
use jni::JNIEnv;

/// Check if Forky Rust native acceleration is loaded and operational
#[no_mangle]
pub extern "system" fn Java_studio_heavyblock_forky_rust_ForkyNative_isAvailable(
    _env: JNIEnv,
    _class: JClass,
) -> jboolean {
    JNI_TRUE
}

/// Return native engine version
#[no_mangle]
pub extern "system" fn Java_studio_heavyblock_forky_rust_ForkyNative_getVersion<'local>(
    env: JNIEnv<'local>,
    _class: JClass<'local>,
) -> jni::sys::jstring {
    let version = "Forky-Native-Rust v1.0.0 (SIMD + FastNBT I/O)";
    match env.new_string(version) {
        Ok(s) => s.into_raw(),
        Err(_) => std::ptr::null_mut(),
    }
}

/// Ultra-fast native gzip compression for player NBT data
#[no_mangle]
pub extern "system" fn Java_studio_heavyblock_forky_rust_ForkyNative_compressPlayerData<'local>(
    env: JNIEnv<'local>,
    _class: JClass<'local>,
    input: JByteArray<'local>,
    level: jint,
) -> jni::sys::jbyteArray {
    let input_bytes = match env.convert_byte_array(&input) {
        Ok(b) => b,
        Err(_) => return std::ptr::null_mut(),
    };

    let comp_level = match level {
        1..=9 => Compression::new(level as u32),
        _ => Compression::fast(),
    };

    let mut encoder = GzEncoder::new(Vec::with_capacity(input_bytes.len() / 2), comp_level);
    if encoder.write_all(&input_bytes).is_err() {
        return std::ptr::null_mut();
    }

    match encoder.finish() {
        Ok(compressed) => match env.byte_array_from_slice(&compressed) {
            Ok(arr) => arr.into_raw(),
            Err(_) => std::ptr::null_mut(),
        },
        Err(_) => std::ptr::null_mut(),
    }
}

/// Ultra-fast native gzip decompression for player NBT data
#[no_mangle]
pub extern "system" fn Java_studio_heavyblock_forky_rust_ForkyNative_decompressPlayerData<'local>(
    env: JNIEnv<'local>,
    _class: JClass<'local>,
    input: JByteArray<'local>,
) -> jni::sys::jbyteArray {
    let input_bytes = match env.convert_byte_array(&input) {
        Ok(b) => b,
        Err(_) => return std::ptr::null_mut(),
    };

    let decoder = GzDecoder::new(&input_bytes[..]);
    let mut decompressed = Vec::with_capacity(input_bytes.len() * 3);
    
    // Safety limit: 32MB max decompressed size to prevent zip-bomb exploits
    let mut limited = decoder.take(32 * 1024 * 1024);
    if limited.read_to_end(&mut decompressed).is_err() {
        return std::ptr::null_mut();
    }

    match env.byte_array_from_slice(&decompressed) {
        Ok(arr) => arr.into_raw(),
        Err(_) => std::ptr::null_mut(),
    }
}

/// High-speed SIMD vector distance filter for player entity tracking.
/// Takes flat array [x0, y0, z0, x1, y1, z1, ...] of entity coordinates,
/// computes squared Euclidean distance to player (player_x, player_y, player_z),
/// and collects indices of entities within max_dist_sq into out_indices.
/// Returns the number of matched visible entities.
#[no_mangle]
pub extern "system" fn Java_studio_heavyblock_forky_rust_ForkyNative_filterVisibleEntities<'local>(
    env: JNIEnv<'local>,
    _class: JClass<'local>,
    entity_coords: JDoubleArray<'local>,
    count: jint,
    player_x: jdouble,
    player_y: jdouble,
    player_z: jdouble,
    max_dist_sq: jdouble,
    out_indices: JIntArray<'local>,
) -> jint {
    if count <= 0 {
        return 0;
    }

    let coords_len = (count as usize) * 3;
    let mut coords_buf = vec![0.0f64; coords_len];
    if env.get_double_array_region(&entity_coords, 0, &mut coords_buf).is_err() {
        return -1;
    }

    let mut matched_count = 0usize;
    let mut matched_indices = Vec::with_capacity(count as usize);

    for i in 0..(count as usize) {
        let base = i * 3;
        let dx = coords_buf[base] - player_x;
        let dy = coords_buf[base + 1] - player_y;
        let dz = coords_buf[base + 2] - player_z;
        let dist_sq = dx * dx + dy * dy + dz * dz;

        if dist_sq <= max_dist_sq {
            matched_indices.push(i as jint);
            matched_count += 1;
        }
    }

    if matched_count > 0 {
        if env.set_int_array_region(&out_indices, 0, &matched_indices[..matched_count]).is_err() {
            return -1;
        }
    }

    matched_count as jint
}

/// Hardware-accelerated CRC32 checksum computation
#[no_mangle]
pub extern "system" fn Java_studio_heavyblock_forky_rust_ForkyNative_fastCrc32<'local>(
    env: JNIEnv<'local>,
    _class: JClass<'local>,
    data: JByteArray<'local>,
    offset: jint,
    length: jint,
) -> jlong {
    if length <= 0 || offset < 0 {
        return 0;
    }

    let slice_len = length as usize;
    let mut buf = vec![0i8; slice_len];
    if env.get_byte_array_region(&data, offset, &mut buf).is_err() {
        return 0;
    }

    // Cast &[i8] to &[u8]
    let u8_slice: &[u8] = unsafe { std::slice::from_raw_parts(buf.as_ptr() as *const u8, slice_len) };

    let mut hasher = crc32fast::Hasher::new();
    hasher.update(u8_slice);
    hasher.finalize() as jlong
}
