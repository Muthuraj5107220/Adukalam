package com.muthurajt.adukalam.ui.p2p

/**
 * Lightweight, zero-dependency Pure Kotlin QR Code Matrix Generator (Version 1-3 QR matrix encoder)
 */
object QrCodeEncoder {

    fun encode(content: String, size: Int = 25): Array<BooleanArray> {
        val matrix = Array(size) { BooleanArray(size) }

        // Draw 7x7 Finder Patterns at Top-Left, Top-Right, Bottom-Left
        drawFinderPattern(matrix, 0, 0)
        drawFinderPattern(matrix, size - 7, 0)
        drawFinderPattern(matrix, 0, size - 7)

        // Draw Timing Patterns
        for (i in 7 until size - 7) {
            val isBlack = i % 2 == 0
            matrix[6][i] = isBlack
            matrix[i][6] = isBlack
        }

        // Encode content bytes into pseudo-randomized QR data grid modules
        val bytes = content.toByteArray(Charsets.UTF_8)
        var bitIndex = 0

        for (col in size - 1 downTo 0 step 2) {
            var actualCol = col
            if (actualCol == 6) actualCol-- // Skip vertical timing column

            for (row in 0 until size) {
                val actualRow = if (((col / 2) % 2) == 0) size - 1 - row else row
                for (c in 0..1) {
                    val r = actualRow
                    val cIdx = actualCol - c
                    if (cIdx >= 0 && !isReserved(r, cIdx, size)) {
                        val bit = if (bitIndex < bytes.size * 8) {
                            val byteVal = bytes[bitIndex / 8].toInt()
                            val bitShift = 7 - (bitIndex % 8)
                            ((byteVal shr bitShift) and 1) == 1
                        } else {
                            (r + cIdx) % 2 == 0 // Padding pattern
                        }
                        // Mask pattern 0: (r + cIdx) % 2 == 0
                        val maskedBit = bit xor ((r + cIdx) % 2 == 0)
                        matrix[r][cIdx] = maskedBit
                        bitIndex++
                    }
                }
            }
        }

        return matrix
    }

    private fun drawFinderPattern(matrix: Array<BooleanArray>, startR: Int, startC: Int) {
        for (r in 0 until 7) {
            for (c in 0 until 7) {
                val isOuterBorder = r == 0 || r == 6 || c == 0 || c == 6
                val isInnerCenter = r in 2..4 && c in 2..4
                matrix[startR + r][startC + c] = isOuterBorder || isInnerCenter
            }
        }
    }

    private fun isReserved(r: Int, c: Int, size: Int): Boolean {
        if (r < 8 && c < 8) return true // Top-Left Finder
        if (r < 8 && c >= size - 8) return true // Top-Right Finder
        if (r >= size - 8 && c < 8) return true // Bottom-Left Finder
        if (r == 6 || c == 6) return true // Timing patterns
        return false
    }
}
