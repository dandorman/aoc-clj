(ns aoc.y2019.d01
  (:require
    [clojure.string :as str]))

(defn parse-input [input]
  (mapv #(Long/parseLong %) (str/split-lines input)))

(defn part-1 [input]
  (transduce
    (comp
      (map #(quot % 3))
      (map #(- % 2)))
    +
    (parse-input input)))

(defn part-2 [input]
  (transduce
    (map (fn [n]
           (->> n
                (iterate #(-> % (quot 3) (- 2)))
                (take-while pos?)
                (drop 1)
                (reduce +))))
    +
    (parse-input input)))
