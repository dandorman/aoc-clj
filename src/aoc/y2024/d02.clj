(ns aoc.y2024.d02
  (:require
    [clojure.edn :as edn]
    [clojure.string :as str]))

(defn parse-input [input]
  (->> input
       str/split-lines
       (mapv #(edn/read-string (str \[ % \])))))

(defn safe? [report]
  (and
    (reduce (fn [dir [a b]]
              (let [dist (- a b)
                    dir' (if (neg? dist) :desc :asc)]
                (cond
                  (not (< 0 (abs dist) 4))
                  (reduced false)

                  (nil? dir)
                  dir'

                  (not= dir dir')
                  (reduced false)

                  :else
                  dir)))
            nil
            (partition 2 1 report))
    true))

(defn part-1 [input]
  (->> input
       parse-input
       (filter safe?)
       count))

(defn dampened-safe? [report]
  (let [reports (concat [report]
                        (map (fn [idx]
                               (vec (concat (subvec report 0 idx)
                                            (subvec report (inc idx)))))
                             (range (count report))))]
    (some safe? reports)))

(defn part-2 [input]
  (->> input
       parse-input
       (filter dampened-safe?)
       count))
