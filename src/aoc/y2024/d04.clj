(ns aoc.y2024.d04
  (:require
    [clojure.string :as str]))

(defn parse-input [input]
  (->> input str/split-lines (into [])))

(defn xmas? [grid [letter & letters] pos delta]
  (if (nil? letter)
    true
    (let [grid-letter (get-in grid pos)]
      (if (= grid-letter letter)
        (recur grid letters (-> pos
                                (update 0 + (first delta))
                                (update 1 + (peek delta)))
                            delta)
        false))))

(defn xmases [grid pos]
  (for [dr (range -1 2)
        dc (range -1 2)
        :let [delta [dr dc]]
        :when (and (not= 0 dr dc)
                   (xmas? grid "XMAS" pos delta))]
    [pos delta]))

(defn part-1 [input]
  (let [grid (parse-input input)]
    (->> (for [row (range (count grid))
               col (range (count (nth grid row)))]
           [row col])
         (mapcat (partial xmases grid))
         count)))

(defn xmas-cross? [grid pos]
  (if (= \A (get-in grid pos))
    (let [diag1-a (get-in grid (-> pos (update 0 dec) (update 1 dec)))
          diag1-b (get-in grid (-> pos (update 0 inc) (update 1 inc)))
          diag2-a (get-in grid (-> pos (update 0 dec) (update 1 inc)))
          diag2-b (get-in grid (-> pos (update 0 inc) (update 1 dec)))]
      (and (or (and (= diag1-a \M) (= diag1-b \S))
               (and (= diag1-a \S) (= diag1-b \M)))
           (or (and (= diag2-a \M) (= diag2-b \S))
               (and (= diag2-a \S) (= diag2-b \M)))))
    false))

(defn part-2 [input]
  (let [grid (parse-input input)]
    (->> (for [row (range 1 (dec (count grid)))
               col (range 1 (dec (count (nth grid row))))]
           [row col])
         (filter (partial xmas-cross? grid))
         count)))
