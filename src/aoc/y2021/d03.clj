;; # Day Three

(ns aoc.y2021.d03
  (:require [clojure.string :as str]))

(defn parse-input [input]
  (str/split-lines input))

(defn ->int [binary-str]
  (Integer/parseInt binary-str 2))

;; ## Part One

(defn update-frequency-vec [frequency-vec input]
  (reduce (fn [v idx]
            (update v idx (fnil ({\0 dec \1 inc} (nth input idx)) 0)))
          frequency-vec
          (range (count input))))

(defn frequency-vec->binary-str [frequency-vec]
  (->> frequency-vec
       (map #(if (pos? %) \1 \0))
       (apply str)))

(defn gamma [input]
  (->> input
       (reduce #(update-frequency-vec %1 %2) [])
       frequency-vec->binary-str))

(defn part-1 [input]
  (let [gamma (gamma (parse-input input))
        epsilon (apply str (map {\0 \1 \1 \0} gamma))]
    (* (->int gamma) (->int epsilon))))

;; ## Part Two

(defn common+rare [numbers n]
  (let [{zeroes \0 ones \1} (group-by #(nth % n) numbers)]
    (if (< (count ones) (count zeroes))
      [zeroes ones]
      [ones zeroes])))

(def common (comp first common+rare))

(def rare (comp second common+rare))

(defn whittle-by [f numbers]
  (first
    (reduce (fn [remaining n]
              (if (= 1 (count remaining))
                (reduced remaining)
                (f remaining n)))
            numbers
            (range 1 (count (first numbers))))))

(def whittle-by-common (partial whittle-by common))

(def whittle-by-rare (partial whittle-by rare))

(defn part-2 [input]
  (let [[oxygen co2] (common+rare (parse-input input) 0)
        oxygen (whittle-by-common oxygen)
        co2 (whittle-by-rare co2)]
    (* (->int oxygen) (->int co2))))
