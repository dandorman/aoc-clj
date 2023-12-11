(ns aoc.y2023.d11
  (:require
    [clojure.math.combinatorics :as combo]
    [clojure.set :as set]
    [clojure.string :as str]))

;;
;; parse-input
;;

(defn galaxies [rows]
  (into #{}
        (for [r (range (count rows))
              c (range (count (nth rows r)))
              :let [location [r c]
                    point (get-in rows location)]
              :when (= point \#)]
          location)))

(defn parse-input [input]
  (->> input
       str/split-lines
       (mapv vec)
       galaxies))

;;
;; utils
;;

(defn min-max [vals]
  (println :vals vals)
  ((juxt (partial apply min) (partial apply max)) vals))

(defn render [galaxies]
  (println galaxies)
  (let [[min-row max-row] (min-max (map #(nth % 0) galaxies))
        [min-col max-col] (min-max (map #(nth % 1) galaxies))]
    (println min-row max-row min-col max-col)
    (doseq [row (range min-row (inc max-row))]
      (doseq [col (range min-col (inc max-col))]
        (if (contains? galaxies [row col])
          (print \#)
          (print \.)))
      (println))))

;;
;; logic
;;

(defn expand* [galaxies factor axis]
  (let [axis-indexes (into #{} (map #(nth % axis)) galaxies)
        gaps (into (sorted-set)
                   (set/difference (into #{}
                                         (range (inc (apply min axis-indexes))
                                                (apply max axis-indexes)))
                                   axis-indexes))]
    (loop [gaps gaps
           galaxies galaxies]
      (if (empty? gaps)
        galaxies
        (let [[gap & rst] gaps
              affected (filter #(< gap (nth % axis)) galaxies)
              galaxies' (reduce (fn [gs g]
                                  (-> gs
                                      (disj g)
                                      (conj (update g axis + (dec factor)))))
                                galaxies
                                affected)
              gaps' (mapv (partial + (dec factor)) rst)]
          (recur gaps' galaxies'))))))

(defn expand [galaxies factor]
  (-> galaxies
      (expand* factor 0)
      (expand* factor 1)))

(defn distance [[r1 c1] [r2 c2]]
  (let [rd (abs (- r2 r1))
        cd (abs (- c2 c1))]
    (+ rd cd)))

(defn distances [galaxies expansion]
  (let [galaxy-combos (-> galaxies
                          (expand expansion)
                          (combo/combinations 2))]
    (transduce (map (partial apply distance)) + galaxy-combos)))

(defn part-1 [input]
  (-> input parse-input (distances 2)))

(defn part-2 [input]
  (-> input parse-input (distances 1000000)))
