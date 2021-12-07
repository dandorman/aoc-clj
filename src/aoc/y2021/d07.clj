(ns aoc.y2021.d07
  (:require [clojure.edn :as edn]))

(defn parse-input [input]
  (edn/read-string (str \[ input \])))

(defn part-1 [input]
  (let [nums (parse-input input)
        median (nth (sort nums) (/ (count nums) 2))]
    (transduce
         (map #(Math/abs (- % median)))
         +
         nums)))

(defn movement-cost [a b]
  (let [distance (Math/abs (- a b))]
    (/ (* distance (inc distance)) 2)))

(defn cost [nums dest]
  (transduce
    (map #(movement-cost % dest))
    +
    nums))

(defn part-2 [input]
  (let [nums (parse-input input)
        mean (double (/ (reduce + nums) (count nums)))]
    (long
      (min
        (cost nums (Math/floor mean))
        (cost nums (Math/ceil mean))))))
