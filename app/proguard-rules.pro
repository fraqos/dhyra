# Keep only metadata used by runtime annotation/signature inspection.
# QR generation calls ZXing APIs directly, so R8 can retain only reachable encoder code.
-keepattributes *Annotation*
-keepattributes Signature
