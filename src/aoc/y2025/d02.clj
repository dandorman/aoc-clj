(ns aoc.y2025.d02
  (:require
    [clojure.string :as str]))

(defn parse-input [input]
  (as-> input i
        (str/trim-newline i)
        (str/split i #"\D")
        (map Long/parseLong i)
        (partition 2 i)))

(partition 2 "foof")

(range 0 6 3)

(subs "foo" 1 2)

(defn invalid-id? [id]
  (let [id-str (str id)
        id-str-count (count id-str)]
    (if (even? id-str-count)
      (let [halfway (/ id-str-count 2)
            left (subs id-str 0 halfway)
            right (subs id-str halfway)]
        (= left right))
      false)))

(defn invalid-ids [[start end]]
  (filter invalid-id? (range start (inc end))))

(defn part-1 [input]
  (->> input
       parse-input
       (mapcat invalid-ids)
       (reduce +)))

(defn invalid-id-2?* [id-str size]
  (let [s (subs id-str 0 size)]
    (reduce (fn [_ idx]
              (if (= s (subs id-str idx (+ idx size)))
                true
                (reduced false)))
            true
            (range size (count id-str) size))))

(defn valid-sizes [s]
  (filter #(zero? (mod (count s) %))
          (range 1 (inc (quot (count s) 2)))))

(defn invalid-id-2? [id]
  (if (<= 10 id)
    (let [id-str (str id)]
      (some #(invalid-id-2?* id-str %)
            (reverse (valid-sizes id-str))))
    false))

(defn invalid-ids-2 [[start end]]
  (filter invalid-id-2? (range start (inc end))))

(defn part-2 [input]
  (->> input
       parse-input
       (mapcat invalid-ids-2)
       (reduce +)))

(comment
  (require 'hashp.core)
  (require '[aoc.util :as u])
  (let [in (u/input 2025 2 "example")]
    (part-2 in)
    #_(parse-input in)))
