(ns aoc.y2023.d16
  (:require
    [net.cgrand.xforms.rfs :as rfs]
    [clojure.set :as set]
    [clojure.string :as str]))

(defn parse-input [input]
  (->> input
       str/split-lines
       (mapv vec)))

(defmulti move (fn [_ [_ dir]] dir))

(defmethod move :up
  [{cave :cave} [[row _ :as pos] _ :as beam]]
  (let [row' (dec row)]
    (when (<= 0 row')
      (let [pos' (assoc pos 0 row')
            beam' (assoc beam 0 pos')]
        (case (get-in cave pos')
          \/ [(assoc beam' 1 :right)]
          \\ [(assoc beam' 1 :left)]
          \- [(assoc beam' 1 :left) (assoc beam' 1 :right)]
          [beam'])))))

(defmethod move :down
  [{cave :cave} [[row _ :as pos] _ :as beam]]
  (let [row' (inc row)]
    (when (< row' (count cave))
      (let [pos' (assoc pos 0 row')
            beam' (assoc beam 0 pos')]
        (case (get-in cave pos')
          \/ [(assoc beam' 1 :left)]
          \\ [(assoc beam' 1 :right)]
          \- [(assoc beam' 1 :left) (assoc beam' 1 :right)]
          [beam'])))))

(defmethod move :left
  [{cave :cave} [[_ col :as pos] _ :as beam]]
  (let [col' (dec col)]
    (when (<= 0 col')
      (let [pos' (assoc pos 1 col')
            beam' (assoc beam 0 pos')]
        (case (get-in cave pos')
          \/ [(assoc beam' 1 :down)]
          \\ [(assoc beam' 1 :up)]
          \| [(assoc beam' 1 :up) (assoc beam' 1 :down)]
          [beam'])))))

(defmethod move :right
  [{cave :cave} [[row col :as pos] _ :as beam]]
  (let [col' (inc col)]
    (when (< col' (count (nth cave row)))
      (let [pos' (assoc pos 1 col')
            beam' (assoc beam 0 pos')]
        (case (get-in cave pos')
          \/ [(assoc beam' 1 :up)]
          \\ [(assoc beam' 1 :down)]
          \| [(assoc beam' 1 :up) (assoc beam' 1 :down)]
          [beam'])))))

(defn step-beam [{seen :seen :as state} beam]
  (if-let [beams (->> beam
                      (move state)
                      (remove seen)
                      seq)]
    (-> state
        (update :beams #(as-> % b (disj b beam) (apply conj b beams)))
        (update :tiles conj (ffirst beams))
        (update :seen set/union (set beams)))
    (update state :beams disj beam)))

(defn step [{beams :beams :as state}]
  (reduce step-beam state beams))

(defn energized-tiles [cave start]
  (let [state {:cave cave
               :beams #{start}
               :seen #{}
               :tiles #{}}]
    (->> state
         (iterate step)
         (drop-while #(not (empty? (:beams %))))
         first
         :tiles
         count)))

(defn part-1 [input]
  (-> input
      parse-input
      (energized-tiles [[0 -1] :right])))

(defn part-2 [input]
  (let [cave (parse-input input)
        top (map #(vector [-1 %] :down) (range (count (first cave))))
        left (map #(vector [% -1] :right) (range (count cave)))
        right (map #(vector [(count (first cave)) %] :left) (range (count cave)))
        bottom (map #(vector [(count cave) %] :up) (range (count (first cave))))]
    (transduce (map (partial energized-tiles cave)) rfs/max (concat top left right bottom))))
