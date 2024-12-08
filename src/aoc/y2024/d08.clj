(ns aoc.y2024.d08
  (:require
    [aoc.util :as u]
    [clojure.math.combinatorics :as combo]
    [clojure.set :as set]
    [dom-top.core :refer [loopr]]))

(defn parse-input [input]
  (let [grid (u/str->grid input)
        freq->antennae (loopr [freq->antennae {}]
                              [row (range (count grid))
                               col (range (count (nth grid row)))]
                              (let [c (get-in grid [row col])]
                                (if (not= c \.)
                                  (recur (update freq->antennae c (fnil conj []) [row col]))
                                  (recur freq->antennae))))]
    {:grid grid
     :height (count grid)
     :width (count (first grid))
     :freq->antennae freq->antennae}))

(defn slope [[r1 c1] [r2 c2]]
  [(- r2 r1) (- c2 c1)])

(defn antinodes [[r1 c1 :as p1] [r2 c2 :as p2]]
  (let [[sr sc] (slope p1 p2)]
    #{[(+ r1 (- sr)) (+ c1 (- sc))]
      [(+ r2 sr) (+ c2 sc)]}))

(defn next-antinodes [antennae]
  (let [pairs (combo/combinations antennae 2)]
    (transduce
      (map (fn [[p1 p2]] (antinodes p1 p2)))
      set/union
      #{}
      pairs)))

(defn part-1 [input]
  (let [{:keys [freq->antennae height width]} (parse-input input)]
    (->> freq->antennae
         vals
         (reduce #(set/union %1 (next-antinodes %2)) #{})
         (filter (fn [[r c]] (and (< -1 r width)
                                  (< -1 c height))))
         count)))

(defn antinode-line*
  ([p s opts]
   (antinode-line* #{} p s opts))
  ([nodes [r c :as p] [sr sc :as slope] {:keys [height width] :as opts}]
   (if (and (< -1 r height)
            (< -1 c width))
     (recur (conj nodes p)
            [(+ r sr) (+ c sc)]
            slope
            opts)
     nodes)))

(defn antinode-line [p1 p2 opts]
  (let [[sr sc :as s] (slope p1 p2)]
    (set/union
      (antinode-line* p1 [(- sr) (- sc)] opts)
      (antinode-line* p2 s opts))))

(defn all-antinodes [antennae & opts]
  (let [pairs (combo/combinations antennae 2)]
    (transduce
      (map (fn [[p1 p2]] (antinode-line p1 p2 opts)))
      set/union
      #{}
      pairs)))

(defn part-2 [input]
  (let [{:keys [freq->antennae height width]} (parse-input input)]
    (->> freq->antennae
         vals
         (reduce #(set/union %1 (all-antinodes %2 :height height :width width)) #{})
         count)))
