(ns aoc.y2021.d13
  (:require [clojure.edn :as edn]
            [clojure.string :as str]))

(defn parse-input [input]
  (let [[points [_ & folds]] (split-with (complement empty?) (str/split-lines input))
        points (reduce (fn [s point]
                         (let [[x y] (edn/read-string (str \[ point \]))]
                           (conj s {:x x :y y})))
                       #{}
                       points)
        folds (reduce (fn [v fold]
                        (let [[_ axis at] (re-matches #".*([xy])=(\d+)" fold)]
                          (conj v {:axis (keyword axis) :at (Long/parseLong at)})))
                      []
                      folds)]
    {:points points :folds folds}))

(defn fold-at [points {:keys [axis at]}]
  (persistent!
    (reduce (fn [new-points point]
              (if (< at (get point axis))
                (conj! new-points (update point axis #(- % (* 2 (- % at)))))
                (conj! new-points point)))
            (transient #{})
            points)))

(defn part-1 [input]
  (let [{:keys [points folds]} (parse-input input)
        fold (first folds)]
    (count (fold-at points fold))))

(defn display [points]
  (let [xs (map :x points)
        ys (map :y points)
        [min-x max-x] (apply (juxt min max) xs)
        [min-y max-y] (apply (juxt min max) ys)]
    (doseq [y (range min-y (inc max-y))]
      (doseq [x (range min-x (inc max-x))]
        (if (points {:x x :y y})
          (print "█")
          (print " ")))
      (println))))

(defn part-2 [input]
  (let [{:keys [points folds]} (parse-input input)]
    (reduce fold-at points folds)))
