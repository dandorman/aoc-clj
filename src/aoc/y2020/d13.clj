(ns aoc.y2020.d13
  (:require [clojure.string :as str]))

(defn buses [s]
  (->> (str/split s #",")
       (remove #{"x"})
       (map #(Long/parseLong %))))

(defn parse [[ts b]]
  [(Long/parseLong ts) (buses b)])

(defn part-1 [input]
  (let [[ts buses] (parse input)
        [id departure] (->> buses
                            (map (fn [n] (iterate (fn [[a b]] [a (+ b a)]) [n n])))
                            (map (partial drop-while (fn [[_ n]] (<= n ts))))
                            (map first)
                            (sort-by second)
                            first)]
    (* id (- departure ts))))

; Adapted from Vincent Cantin's elegant solution:
;     https://github.com/green-coder/advent-of-code-2020/blob/d390cceaa8ad907c6d906ae8845541b3200d7435/src/aoc/day_13.clj

(defn bus-constraints [input]
  (->> (str/split input #",")
       (map-indexed (fn [i s] [s i]))
       (remove (fn [[s _]] (= s "x")))
       (map (fn [[s i]] [(Long/parseLong s) i]))))

(defn part-2 [[_ input]]
  (->> input
       bus-constraints
       (reduce (fn [[distance1 offset1] [distance2 offset2]]
                 (let [steps (iterate #(+ % distance1) offset1)
                       ts (->> steps
                               (filter #(zero? (mod (+ % offset2) distance2)))
                               first)]
                   [(* distance1 distance2) ts])))
       second))
