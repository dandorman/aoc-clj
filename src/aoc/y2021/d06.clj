(ns aoc.y2021.d06
  (:require [clojure.edn :as edn]))

(defn parse-input [input]
  (frequencies (edn/read-string (str \[ input \]))))

(defn step [days->fish]
  (reduce-kv (fn [m days fish]
               (let [new-day (dec days)]
                 (cond
                   (neg? new-day) (-> m
                                      (update 6 (fnil + 0) fish)
                                      (update 8 (fnil + 0) fish))
                   :else (update m new-day (fnil + 0) fish))))
             {}
             days->fish))

(defn step-days [days->fish days]
  (->> days->fish
       (iterate step)
       (drop days)
       first))

(defn solution [days]
  (fn [input]
    (let [days->fish (-> input
                         parse-input
                         (step-days days)
                         vals)]
      (reduce + days->fish))))

(def part-1 (solution 80))

(def part-2 (solution 256))
