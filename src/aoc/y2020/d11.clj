(ns aoc.y2020.d11
  (:require [clojure.string :as str]))

(defn ->seating [input]
  (mapv vec input))

(defn adjacent [_seats [row col]]
  (for [row-delta (range -1 2)
        col-delta (range -1 2)
        :when (not (and (zero? row-delta) (zero? col-delta)))]
    [(+ row row-delta) (+ col col-delta)]))

(defn sightlines [seats [row col]]
  (for [row-delta (range -1 2)
        col-delta (range -1 2)
        :when (not= 0 row-delta col-delta)]
    (->> [row col]
         (iterate (fn [[r c]] [(+ r row-delta) (+ c col-delta)]))
         (drop 1)
         (drop-while (fn [[r c]]
                       (and (< -1 r (count seats))
                            (< -1 c (count (nth seats r)))
                            (= \. (get-in seats [r c])))))
         first)))

(defn count-occupied
  ([seats]
   (->> seats
        (filter #{\#})
        count))
  ([seats coords]
   (->> coords
        (map #(get-in seats %))
        count-occupied)))

(defn step-seat [seats lookup-seats crowded row col]
  (let [seat (get-in seats [row col])]
    (if (= seat \.)
      \.
      (let [occupied (count-occupied seats (lookup-seats seats [row col]))]
        (cond
          (and (= seat \L) (zero? occupied)) \#
          (and (= seat \#) (<= crowded occupied)) \L
          :else seat)))))

(defn step [lookup-seats crowded seats]
  (mapv (fn [row]
          (mapv (partial step-seat seats lookup-seats crowded row)
                (range (count (nth seats row)))))
        (range (count seats))))

(defn solve [input lookup-seats crowded]
  (let [seats (->seating (str/split-lines input))]
    (->> seats
         (iterate (partial step lookup-seats crowded))
         (partition 2 1)
         (drop-while (fn [[a b]] (not= a b)))
         ffirst
         flatten
         count-occupied)))

(defn part-1 [input]
  (solve input adjacent 4))

(defn part-2 [input]
  (solve input sightlines 5))
