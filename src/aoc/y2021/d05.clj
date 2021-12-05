(ns aoc.y2021.d05
  (:require [clojure.edn :as edn]
            [clojure.string :as str]
            [net.cgrand.xforms :as x]))

(defn parse-input [input]
  (->> input
       str/split-lines
       (into []
             (comp
               (map #(str/split % #" -> "))
               (map (fn [x] (mapv #(edn/read-string (str \[ % \])) x)))))))

(defn straight? [[[x1 y1] [x2 y2]]]
  (or (= x1 x2) (= y1 y2)))

(defn points [[[x1 y1] [x2 y2]]]
  (let [length (inc (max (Math/abs (- x2 x1)) (Math/abs (- y2 y1))))
        x-cmp (compare x2 x1)
        x-coords (iterate #(+ % x-cmp) x1)
        y-cmp (compare y2 y1)
        y-coords (iterate #(+ % y-cmp) y1)]
    (take length (map vector x-coords y-coords))))

(defn part-1 [input]
  (->> input
       parse-input
       (into {}
             (comp
               (filter straight?)
               (mapcat points)
               (x/by-key identity x/count)))
       (filter (fn [[_ v]] (< 1 v)))
       count))

(defn part-2 [input]
  (->> input
       parse-input
       (into {}
             (comp
               (mapcat points)
               (x/by-key identity x/count)))
       (filter (fn [[_ v]] (< 1 v)))
       count))

(defn draw [point->frequency]
  (let [points (keys point->frequency)
        max-x (->> points (map first) (apply max))
        max-y (->> points (map peek) (apply max))]
    (doseq [y (range (inc max-y))]
      (doseq [x (range (inc max-x))]
        (print (get point->frequency [x y] \.)))
      (println))))