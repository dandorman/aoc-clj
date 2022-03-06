(ns aoc.y2020.d01
  (:require [clojure.math.combinatorics :as combo]))

(defn combinations [n coll]
  (combo/combinations coll n))

(defn solve [n reader]
  (->> reader
       line-seq
       (map #(Long/parseLong %))
       (combinations n)
       (filter (fn [args] (= 2020 (apply + args))))
       (map (fn [args] (apply * args)))
       first))

(def part-1 (partial solve 2))

(def part-2 (partial solve 3))
