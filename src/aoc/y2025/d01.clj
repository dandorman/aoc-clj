(ns aoc.y2025.d01
  (:require
    [clojure.string :as str]))

(defn parse-line [line]
  (let [[_ dir magnitude] (re-matches #"^([LR])(\d+)$" line)
        magnitude (Long/parseLong magnitude)]
    (if (= dir "R")
      magnitude
      (- magnitude))))

(defn parse-input [input]
  (->> input
       str/split-lines
       (map parse-line)))

(defn spin-dial [dial magnitude]
  (mod (+ dial magnitude) 100))

(defn part-1 [input]
  (let [magnitudes (parse-input input)]
    (loop [[magnitude & magnitudes] magnitudes
           dial 50
           zeros 0]
      (if (nil? magnitude)
        zeros
        (let [dial' (spin-dial dial magnitude)
              zeros' (cond-> zeros (zero? dial') inc)]
          (recur magnitudes dial' zeros'))))))

(defn spin-dial-with-zero-count [dial magnitude]
  (let [dial' (spin-dial dial magnitude)
        magnitude' (rem magnitude 100)
        spins (quot (abs magnitude) 100)]
    [dial' (+ spins (cond
                      (and (not (zero? dial)) (neg? magnitude') (<= dial (abs magnitude')))
                      1

                      (and (not (zero? dial)) (<= (- 100 dial) magnitude'))
                      1

                      :else
                      0))]))


(defn part-2 [input]
  (let [magnitudes (parse-input input)]
    (loop [[magnitude & magnitudes] magnitudes
           dial 50
           zeros 0]
      (if (nil? magnitude)
        zeros
        (let [[dial' zeros'] (spin-dial-with-zero-count dial magnitude)]
          (recur magnitudes dial' (+ zeros zeros')))))))

(comment
  (require 'hashp.core)
  (require '[aoc.util :as u])
  (let [in (u/input 2025 1 "example")]
    (part-2 in)))
