#!/usr/bin/env bash
# Rust ইঞ্জিন বানিয়ে app/src/main/jniLibs-এ বসায় (শুধু arm64-v8a, আধুনিক ফোন)
set -e
cd "$(dirname "$0")/rust-engine"
cargo test            # আগে টেস্ট চালিয়ে দেখে
cargo ndk -t arm64-v8a -o ../app/src/main/jniLibs build --release
echo "✔ Rust ইঞ্জিন তৈরি: app/src/main/jniLibs/arm64-v8a/libmastercut_engine.so"
