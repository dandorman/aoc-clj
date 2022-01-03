(ns aoc.y2021.d01
  (:require [clojure.string :as str]
            [net.cgrand.xforms :as x]))

(defn parse-input [input]
  (->> input
       str/split-lines
       (map #(Long/parseLong %))))

(defn solve [depths]
  (->> depths
       (into []
             (comp (x/partition 2 1)
                   (filter (fn [[a b]] (< a b)))))
       count))

(defn part-1 [input]
  (->> input
       parse-input
       solve))

(defn part-2 [input]
  (->> input
       parse-input
       (into [] (x/partition 3 1 (x/reduce +)))
       solve))
