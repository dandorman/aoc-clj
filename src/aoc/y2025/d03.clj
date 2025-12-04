(ns aoc.y2025.d03
  (:require
    [aoc.util :as u]
    [clojure.string :as str]))

(defn parse-input [input]
  (->> input
       str/split-lines
       (mapv (partial mapv u/char->long))))

(defn index-of-increase
  "First index where the number following another number is greater than its
  predecessor. For example, given the vector [3, 2, 4, 5], the return value is
  2 (2 -> 4)."
  [v]
  (->> v
       (partition 2 1)
       (keep-indexed (fn [idx [a b]]
                       (when (< a b) idx)))
       first))

(defn largest-jolt [size bank]
  (let [remaining (-> bank (subvec 0 (- (count bank) size)) rseq)
        active (-> bank (subvec (- (count bank) size)))]
    (u/digits->long
      (reduce (fn [active frontier]
                (if (< frontier (first active))
                  active
                  (let [idx (or (index-of-increase active)
                                (dec (count active)))]
                    (reduce into [frontier] [(subvec active 0 idx)
                                             (subvec active (inc idx))]))))
              active
              remaining))))

(defn part-1 [input]
  (->> input
       parse-input
       (transduce (map (partial largest-jolt 2)) +)))

(defn part-2 [input]
  (->> input
       parse-input
       (transduce (map (partial largest-jolt 12)) +)))
