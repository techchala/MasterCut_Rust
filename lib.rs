//! MasterCut engine: ভারী গণনার কাজ (অডিও বিশ্লেষণ ইত্যাদি) Rust-এ।
//! Kotlin এর সাথে যোগাযোগ হয় `jni_api` মডিউল দিয়ে (শুধু Android বিল্ডে)।

pub mod audio;

#[cfg(target_os = "android")]
mod jni_api;

pub const VERSION: &str = env!("CARGO_PKG_VERSION");
