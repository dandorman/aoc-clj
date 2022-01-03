(ns aoc.y2021.d04
  (:require [clojure.edn :as edn]
            [clojure.set :as set]
            [clojure.string :as str]
            [net.cgrand.xforms :as x]))

(defn parse-number-list [line]
  (edn/read-string (str \[ line \])))

(defn parse-board [lines]
  (let [rows (mapv parse-number-list lines)
        size (count lines)
        nums (into {}
                   (x/for [row % col (range size)] [(get-in rows [row col]) [row col]])
                   (range size))]
    {:rows (mapv set rows)
     :cols (apply mapv (comp set vector) rows)
     :nums nums}))

(defn parse-input [input]
  (let [[numbers & boards] (str/split-lines input)
        numbers (parse-number-list numbers)
        boards (into []
                     (comp
                       (x/partition 6)
                       (map (partial drop 1))
                       (map parse-board))
                     boards)]
    {:numbers numbers
     :boards boards}))

(defn play-number [board number]
  (if-let [[row col] (get-in board [:nums number])]
    (let [board (-> board
                    (update-in [:rows row] disj number)
                    (update-in [:cols col] disj number))]
      (if (or (empty? (get-in board [:rows row]))
              (empty? (get-in board [:cols col])))
        (assoc board :winner number)
        board))
    board))

(defn winning-boards* [boards [number & numbers]]
  (lazy-seq
    (let [{losers true winners false :or {winners []}} (into {}
                                                             (comp
                                                               (map #(play-number % number))
                                                               (x/by-key (complement :winner) (x/into [])))
                                                             boards)]
      (if losers
        (cons winners (winning-boards* losers numbers))
        [winners]))))

(defn winning-boards [boards numbers]
  (->> (winning-boards* boards numbers)
       (remove empty?)))

(defn sum-remaining-nums [rows]
  (->> rows
       (reduce set/union)
       (reduce +)))

(defn score [{:keys [rows winner]}]
  (* winner (sum-remaining-nums rows)))

(defn part-1 [input]
  (let [{:keys [boards numbers]} (parse-input input)
        [winner] (first (winning-boards boards numbers))]
    (score winner)))

(defn part-2 [input]
  (let [{:keys [boards numbers]} (parse-input input)
        [loser] (last (winning-boards boards numbers))]
    (score loser)))
