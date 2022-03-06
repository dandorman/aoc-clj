(ns aoc.y2020.d06
  (:require [clojure.set :as set]
            [clojure.string :as str]))

(defn part-1 [input]
  (let [groups (str/split input #"\n\n")]
    (transduce
      (comp
        (map #(str/replace % #"[^a-z]" ""))
        (map #(into #{} %))
        (map count))
      +
      groups)))

(defn count-group [group]
  (->> (str/split group #"\n")
       (map #(into #{} %))
       (apply set/intersection)
       count))

(defn part-2 [input]
  (let [groups (str/split input #"\n\n")]
    (->> groups
         (map count-group)
         (reduce +))))
