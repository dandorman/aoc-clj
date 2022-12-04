(ns aoc.y2022.d04
  (:require
    [clojure.string :as str]))

(defn numbers-in [line]
  (let [[_ & numbers] (re-matches #"(\d+)-(\d+),(\d+)-(\d+)" line)]
    (mapv #(Long/parseLong %) numbers)))

(defn fully-contained? [[start1 end1 start2 end2]]
  (or (and (<= start1 start2) (<= end2 end1))
      (and (<= start2 start1) (<= end1 end2))))

(defn part-1 [input]
  (->> input
       str/split-lines
       (into [] (comp
                  (map numbers-in)
                  (filter fully-contained?)))
       count))

(defn overlaps? [[start1 end1 start2 end2]]
  (or (and (<= start1 end2) (<= start2 end1))
      (and (<= start2 end1) (<= start1 end2))))

(defn part-2 [input]
  (->> input
       str/split-lines
       (into [] (comp
                  (map numbers-in)
                  (filter overlaps?)))
       count))
