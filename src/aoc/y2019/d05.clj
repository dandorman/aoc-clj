(ns aoc.y2019.d05
  (:require
    [aoc.y2019.intcode :as intcode]))

(defn part-1 [input]
  (-> input
      intcode/parse-input
      (intcode/output :input 1)))

(defn part-2 [input]
  (-> input
      intcode/parse-input
      (intcode/output :input 5)))
