(ns aoc.y2021.d09
  (:require [clojure.set :as set]
            [clojure.string :as str]
            [net.cgrand.xforms :as x]))

(defn parse-input [input]
  (into []
        (map (fn [x] (x/into [] (map #(- (int %) 48)) x)))
        (str/split-lines input)))

(defn neighbors [grid [row col]]
  (keep
    #(get-in grid %)
    [[(dec row) col]
     [(inc row) col]
     [row (dec col)]
     [row (inc col)]]))

(defn part-1 [input]
  (let [grid (parse-input input)
        low-points (x/for [row %
                           col (range (count (nth grid row)))
                           :let [point (get-in grid [row col])
                                 neighbors (neighbors grid [row col])]
                           :when (every? (partial < point) neighbors)]
                     point)]
    (transduce
      (comp
        low-points
        (map inc))
      +
      (range (count grid)))))

(defn explore-basin [grid basin queue]
  (if-let [[[row col :as current] & queue] queue]
    (cond
      (contains? basin current)
      (recur grid basin queue)

      (= 9 (get-in grid current))
      (recur grid basin queue)

      (nil? (get-in grid current))
      (recur grid basin queue)

      :else
      (let [basin (conj basin current)
            neighbors #{[row (inc col)]
                        [row (dec col)]
                        [(dec row) col]
                        [(inc row) col]}]
        (recur grid basin (set/union queue neighbors))))
    basin))

(defn basins
  ([grid]
   (basins grid [0 0] [] #{}))
  ([grid [row col :as pos] basins seen?]
   (cond
     (< (count grid) row)
     basins

     (< (count (first grid)) col)
     (recur grid [(inc row) 0] basins seen?)

     (seen? pos)
     (recur grid [row (inc col)] basins seen?)

     (= 9 (get-in grid pos))
     (recur grid [row (inc col)] basins seen?)

     :else
     (let [basin (explore-basin grid #{} #{pos})]
       (recur grid [row (inc col)] (conj basins basin) (set/union seen? basin))))))

(defn part-2 [input]
  (let [grid (parse-input input)
        basins (basins grid)]
    (transduce
      (comp
        (map count)
        (x/sort-by -)
        (take 3))
      *
      basins)))
