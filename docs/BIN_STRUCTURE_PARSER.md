# NFS BIN structure parser (read-only)

The first parser pass scans the file and reports byte offsets of known four-byte markers. It never edits the source, guesses payload lengths, or decompresses data.

Recognized signatures:
- Big-endian TPK identifiers: `0xB3320003` and `0xB3320002`.
- Observed NFS markers: `0xB3300000` and `0x33310003`.
- ASCII labels: `JDLZ` and `HUFF`.
- Numeric markers are checked in both byte orders.

The numeric markers are based on observed NFSU2 VINYLS.BIN diagnostics. A marker hit alone does not prove a valid descriptor table or chunk boundary. HUFF is only identified, not decoded.

Safety: 256 KiB input buffer, read-only access, 2 GiB scan cap, 20,000-hit cap, absolute hexadecimal offsets. No decompression, descriptor parsing, texture extraction, or write-back.

Next: validate TPK headers, parse descriptor tables with strict bounds, add bounded JDLZ/HUFF decompression, then round-trip tests before write support.
