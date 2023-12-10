(ns aoc.y2022.d15
  (:require
    [clojure.string :as str]))

(defn distance [{ax :x ay :y} {bx :x by :y}]
  (+ (abs (- ax bx))
     (abs (- ay by))))

(defn parse-line [input]
  (let [[_ & numbers] (re-matches #"Sensor at x=(-?\d+), y=(-?\d+): closest beacon is at x=(-?\d+), y=(-?\d+)" input)
        [sensor-x sensor-y beacon-x beacon-y] (map #(Long/parseLong %) numbers)
        result {:sensor {:x sensor-x
                         :y sensor-y}
                :beacon {:x beacon-x
                         :y beacon-y}}]
    (assoc result :distance (distance (:sensor result) (:beacon result)))))

(defn parse-input [input]
  (->> input
       str/split-lines
       (mapv parse-line)))

(defn sensors-near [sensors target-y]
  (->> sensors
       (into []
             (filter (fn [{:keys [sensor distance]}]
                       (<= (abs (- (:y sensor) target-y))
                           distance))))))

(defn sees-on [{:keys [sensor distance]} target-y]
  (let [target-distance (abs (- (:y sensor) target-y))
        spread (- distance target-distance)]
    {:start (- (:x sensor) spread)
     :end (+ (:x sensor) spread 1)}))


(defn overlaps?* [{start-a :start end-a :end} {start-b :start}]
  (and (<= start-a start-b)
       (<= start-b end-a)))

(defn overlaps? [a b]
  (or (overlaps?* a b)
      (overlaps?* b a)))

(defn into-range [ranges range]
  (let [{overlaps true indies false} (group-by (partial overlaps? range) ranges)]
    (if (seq overlaps)
      (let [overlaps (conj overlaps range)
            min-start (apply min (map :start overlaps))
            max-end (apply max (map :end overlaps))]
        (conj indies {:start min-start :end max-end}))
      (conj indies range))))

(defn part-1 [input n]
  (let [sensors (parse-input input)
        sensors (sensors-near sensors n)
        ranges (map #(sees-on % n) sensors)
        ranges (reduce into-range nil ranges)]
    (transduce
      (map (fn [{:keys [start end]}] (- end start 1)))
      +
      ranges)))

(defn part-2 [input n]
  (let [sensors (parse-input input)
        sensors (sensors-near sensors n)
        ranges (map #(sees-on % n) sensors)
        ranges (reduce into-range nil ranges)]
    (transduce
      (map (fn [{:keys [start end]}] (- end start 1)))
      +
      ranges)))

(comment
  (require 'hashp.core)
  (require '[aoc.util :as u])
  (part-2 (u/input 2022 15 "example") 20))
