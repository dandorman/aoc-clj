(ns aoc.y2022.d13
  (:require
    [clojure.edn :as edn]
    [clojure.string :as str]))

(defn parse-input [input]
  (->> input
       str/split-lines
       (partition 2 3)
       (map (partial mapv edn/read-string))))

(defn my-compare [[a & as :as left] [b & bs :as right]]
  (cond
    (and (nil? a) (nil? b))
    0

    (nil? a)
    -1

    (nil? b)
    1

    (and (number? a) (number? b))
    (case (compare a b)
      -1 -1
      0 (recur as bs)
      1)

    (and (vector? a) (vector? b))
    (case (my-compare a b)
      -1 -1
      0 (recur as bs)
      1)

    (vector? a)
    (recur left (cons [b] bs))

    (vector? b)
    (recur (cons [a] as) right)

    :else
    (throw (ex-info "nope!" #p {:left left :right right}))))

(defn part-1 [input]
  (->> input
       parse-input
       (map-indexed (fn [i [l r]] [(inc i) (my-compare l r)]))
       (keep (fn [[i c?]] (when (neg? c?) i)))
       (reduce +)))

(defn parse-input2 [input]
  (->> input
       str/split-lines
       (remove str/blank?)
       (map edn/read-string)))

(defn part-2 [input]
  (->> input
       parse-input2
       (cons [[2]])
       (cons [[6]])
       (sort my-compare)
       (map vector (iterate inc 1))
       (filter (fn [[_ item]] (#{[[2]] [[6]]} item)))
       (take 2)
       (map first)
       (reduce *)))
