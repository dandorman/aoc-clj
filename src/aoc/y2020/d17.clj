(ns aoc.y2020.d17
  (:require [aoc.y2020.d17.d3 :as d3]
            [aoc.y2020.d17.d4 :as d4]))

(defn solve [parse step input]
  (->> input
       (into [])
       parse
       (iterate step)
       (drop 6)
       first
       count))

(def part-1 (partial solve d3/parse d3/step))

(def part-2 (partial solve d4/parse d4/step))
