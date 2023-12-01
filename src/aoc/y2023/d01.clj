(ns aoc.y2023.d01
  (:require [clojure.string :as str]))

(defn line-number [line]
  (let [digits (->> line
                    (re-seq #"\d")
                    (mapv #(Long/parseLong %)))
        first-digit (first digits)
        last-digit (peek digits)]
    (if (and first-digit last-digit)
      (+ (* 10 first-digit) last-digit)
      0)))

(defn part-1 [input]
  (let [lines (str/split-lines input)]
    (reduce + (map line-number lines))))

(def word->long {"one" 1
                 "two" 2
                 "three" 3
                 "four" 4
                 "five" 5
                 "six" 6
                 "seven" 7
                 "eight" 8
                 "nine" 9})

(def word->long' (into {} (map (fn [[k v]] [(str/reverse k) v]) word->long)))

(defn digit->long [word->long digit]
  (or (word->long digit)
      (Long/parseLong digit)))

(def forward-re (re-pattern (str/join "|" (conj (keys word->long) "\\d"))))
(def reverse-re (re-pattern (str/join "|" (conj (keys word->long') "\\d"))))

(def fdigit (comp (partial digit->long word->long) (partial re-find forward-re)))
(def ldigit (comp (partial digit->long word->long') (partial re-find reverse-re) str/reverse))

(defn line-number-2 [line]
  (let [first-digit (fdigit line)
        last-digit (ldigit line)]
    (if (and first-digit last-digit)
      (+ (* 10 first-digit) last-digit)
      0)))

(defn part-2 [input]
  (let [lines (str/split-lines input)]
    (reduce + (map line-number-2 lines))))
