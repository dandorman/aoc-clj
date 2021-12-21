(ns aoc.y2021.d20
  (:require [clojure.string :as str]))

(defn parse-input [input]
  (let [[algo _ & img] (str/split-lines input)
        algo (vec algo)
        img (mapv (partial apply vector) img)
        img (reduce (fn [rows pos]
                      (assoc-in rows pos (get-in img pos)))
                    {}
                    (for [row (range (count img))
                          col (range (count (nth img row)))]
                      [row col]))]
    {:algo algo
     :img img
     :defaults (if (= \. (first algo))
                 (repeat \.)
                 (cons \. (cycle [(first algo) (peek algo)])))}))

(defn min-max [img]
  (let [[min-row max-row] (apply (juxt min max) (keys img))
        [min-col max-col] (apply (juxt min max) (mapcat keys (vals img)))]
    {:min-row min-row
     :max-row max-row
     :min-col min-col
     :max-col max-col}))

(defn step-pixel [{[default] :defaults :keys [algo img]} [row col]]
  (let [coords (into [] (for [row (range (+ row 1) (- row 2) -1)
                              col (range (+ col 1) (- col 2) -1)]
                          [row col]))
        idx (reduce #(if (= \# (get-in img (nth coords %2) default)) (bit-set %1 %2) %1)
                    0
                    (range (count coords)))]
    (nth algo idx)))

(defn step [{:keys [img] :as state}]
  (let [{:keys [min-row max-row min-col max-col]} (min-max img)
        img' (reduce (fn [rows pos]
                       (assoc-in rows pos (step-pixel state pos)))
                     {}
                     (for [row (range (- min-row 2) (+ max-row 3))
                           col (range (- min-col 2) (+ max-col 3))]
                       [row col]))]
    (-> state
        (assoc :img img')
        (update :defaults rest))))

(defn render [{:keys [img] :as state}]
  (let [{:keys [min-row max-row min-col max-col]} (min-max img)]
    (doseq [row (range min-row (inc max-row))]
      (doseq [col (range min-col (inc max-col))]
        (print (get-in img [row col])))
      (println)))
  state)

(defn solve [steps]
  (fn [input]
    (->> input
         parse-input
         (iterate step)
         (drop steps)
         first
         :img
         vals
         (mapcat vals)
         (filter #{\#})
         count)))

(def part-1 (solve 2))
(def part-2 (solve 50))
