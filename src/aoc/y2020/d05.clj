(ns aoc.y2020.d05
  (:require [clojure.string :as str]))

(defn parse [input]
  (-> input
      (str/replace #"F|B|L|R" {"F" "0" "B" "1" "L" "0" "R" "1"})
      (Long/parseLong 2)))

(defn part-1 [lines]
  (->> lines
       (map parse)
       (apply max)))

(defn part-2 [lines]
  (let [seat-ids (->> lines (map parse) (into #{}))]
    (->> (range)
         (drop-while (complement seat-ids))
         (drop-while seat-ids)
         first)))
