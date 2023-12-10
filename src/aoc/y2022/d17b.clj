(ns aoc.y2022.d17b)

; 0 0000000
; 0 0000000
; 0 0000000
; 0 0011110
(def dash (byte-array [30 0 0 0]))

; 0 0000000
; 0 0001000
; 0 0011100
; 0 0001000
(def plus (byte-array [8 28 8 0]))

; 0 0000000
; 0 0000100
; 0 0000100
; 0 0011100
(def el (byte-array [28 4 4 0]))

; 0 0010000
; 0 0010000
; 0 0010000
; 0 0010000
(def pipe (byte-array [16 16 16 16]))

; 0 0000000
; 0 0000000
; 0 0011000
; 0 0011000
(def square (byte-array [24 24 0 0]))

(defn shift-by [f rock]
  (doseq [idx (range 4)]
    (aset-byte rock idx (f (aget rock idx) 1)))
  rock)

(def shift-left (partial shift-by bit-shift-left))
(def shift-right (partial shift-by bit-shift-right))

(defn render [{:keys [cave active-rock]}])
