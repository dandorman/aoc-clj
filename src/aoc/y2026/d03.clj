(ns aoc.y2026.d03
  (:require
    [aoc.util :as u]
    [clojure.set :as set]
    [net.cgrand.xforms :as x]))

(defn parse-input [input]
  (u/str->grid input))

(defn part-1 [input]
  (let [grid (parse-input input)]
    (transduce
      (x/for [size %
              :let [end (- (count grid) size)]
              left (range 0 end)
              top (range 0 end)
              :let [right (+ left size)
                    bottom (+ top size)
                    corners [[top left] [top right]
                             [bottom left] [bottom right]]]
              :when (every? #(= \# (get-in grid %)) corners)]
        1)
      +
      0
      (range 1 (count grid)))))

(defn part-2 [input]
  (let [grid (parse-input input)]
    (->> (range 1 (count grid))
         (transduce
           (x/for [size %
                   :let [end (- (count grid) size)]
                   left (range 0 end)
                   top (range 0 end)
                   :let [right (+ left size)
                         bottom (+ top size)
                         corners [[top left] [top right]
                                  [bottom left] [bottom right]]]]
               (into #{}
                 (x/for [rotation (range 0 right)
                         :let [corners' #{(-> (nth corners 0) (update 1 + rotation))
                                          (-> (nth corners 1) (update 0 + rotation))
                                          (-> (nth corners 2) (update 0 - rotation))
                                          (-> (nth corners 3) (update 1 - rotation))}]
                         :when (every? #(= \# (get-in grid %)) corners')]
                   corners')))
           set/union
           #{})
         count)))
