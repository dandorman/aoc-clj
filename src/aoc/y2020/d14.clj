(ns aoc.y2020.d14
  (:require [aoc.y2020.d14.part-1 :as part-1]
            [aoc.y2020.d14.part-2 :as part-2]))

(defn solve [input process]
  (reduce + (vals (process input nil {}))))

(defn part-1 [input]
  (solve input part-1/process))

(defn part-2 [input]
  (solve input part-2/process))
