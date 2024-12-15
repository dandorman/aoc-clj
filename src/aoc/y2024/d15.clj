(ns aoc.y2024.d15
  (:require
    [aoc.util :as u]
    [clojure.string :as str]
    [dom-top.core :refer [loopr]]))

(defn parse-input [input]
  (let [[grid-lines moves] (u/contiguous-lines input)
        grid (->> grid-lines (str/join \newline) u/str->grid)
        robot (u/pos-of #(= % \@) grid)]
    {:grid grid
     :moves (apply concat moves)
     :robot robot}))

(defn wall? [grid pos]
  (= \# (get-in grid pos)))

(defn box? [grid pos]
  (or (= \O (get-in grid pos))
      (= \[ (get-in grid pos))
      (= \] (get-in grid pos))))

(defn destination [object move]
  (case move
    \^
    (update object 0 dec)
    \>
    (update object 1 inc)
    \v
    (update object 0 inc)
    \<
    (update object 1 dec)))

(defn all-moves [grid pos dir moves]
  (let [to (destination pos dir)]
    (cond
      (wall? grid to)
      nil

      (box? grid to)
      (recur grid to dir (conj moves {:from pos :to to}))

      :else
      (conj moves {:from pos :to to}))))

(defn apply-changes [grid changes]
  (reduce (fn [g {:keys [from to]}]
            (assoc-in g to (get-in grid from)))
          (reduce (fn [g {from :from}]
                    (assoc-in g from \.))
                  grid
                  changes)
          changes))

(defn gps-sum [{grid :grid}]
  (loopr [sum 0]
         [row (range (u/grid-height grid))
          col (range (u/grid-width grid))]
         (if (#{\O \[} (get-in grid [row col]))
           (recur (+ sum (* 100 row) col))
           (recur sum))))

;;
;; part 1
;;

(defn move-robot [{:keys [grid moves robot] :as state}]
  (let [[move & moves'] moves
        robot' (destination robot move)]
    (if (nil? move)
      state
      (if-let [objects-moving (all-moves grid robot move [])]
        (-> state
            (assoc :grid (apply-changes grid objects-moving))
            (assoc :moves moves')
            (assoc :robot robot'))
        (assoc state :moves moves')))))

(defn part-1 [input]
  (let [state (parse-input input)]
    (->> state
         (iterate move-robot)
         (drop-while #(seq (:moves %)))
         first
         gps-sum)))

;;
;; part 2
;;

(def widen-col {\# [\# \#]
                \O [\[ \]]
                \. [\. \.]
                \@ [\@ \.]})

(defn widen-grid [grid]
  (-> grid
      (->> (mapv (fn [row]
                   (into []
                         (mapcat widen-col)
                         row))))
      (with-meta {:height (u/grid-height grid)
                  :width (* 2 (u/grid-width grid))})))

(defn wide-destinations [grid dir position]
  (let [dest (destination position dir)
        op ({\^ dec \v inc} dir)]
    (case (get-in grid dest)
      \[
      [(update position 0 op)
       (-> position (update 0 op) (update 1 inc))]

      \]
      [(update position 0 op)
       (-> position (update 0 op) (update 1 dec))]

      [(update position 0 op)])))

(defn floor? [grid pos]
  (= \. (get-in grid pos)))

(defn all-wide-moves* [grid positions dir moves]
  (let [moves' (reduce (fn [m pos]
                         (assoc m pos (destination pos dir)))
                       {}
                       positions)
        dests (vals moves')]
    (cond
      (some #(wall? grid %) dests)
      nil

      (every? #(floor? grid %) dests)
      (concat moves (map (fn [[from to]]
                           {:from from :to to})
                         moves'))

      :else
      (recur grid
             (->> moves'
                  keys
                  (mapcat #(wide-destinations grid dir %))
                  (remove #(floor? grid %))
                  (into #{}))
             dir
             (concat moves (map (fn [[from to]]
                                  {:from from :to to})
                                moves'))))))

(defn all-wide-moves [grid position dir []]
  (if (#{\< \>} dir)
    (all-moves grid position dir [])
    (all-wide-moves* grid #{position} dir [])))

(defn move-robot' [{:keys [grid moves robot] :as state}]
  (let [[move & moves'] moves
        robot' (destination robot move)]
    (if (nil? move)
      state
      (if-let [objects-moving (all-wide-moves grid robot move [])]
        (-> state
            (assoc :grid (apply-changes grid objects-moving))
            (assoc :moves moves')
            (assoc :robot robot'))
        (assoc state :moves moves')))))

(defn part-2 [input]
  (let [{:keys [grid moves]} (parse-input input)
        grid (widen-grid grid)
        robot (u/pos-of #(= % \@) grid)
        state {:grid grid :moves moves :robot robot}]
    (->> state
         (iterate move-robot')
         (drop-while #(seq (:moves %)))
         first
         gps-sum)))

;; debugging utilities

(defn clear-screen []
  (print (str (char 27) "[2J"))
  (print (str (char 27) "[;H")))

(defn cli
  "Run this like so:

  ```
  clj -X aoc.y2024.d15/cli
  ```"
  [& _]
  (let [input (u/input 2024 15 "example")
        {:keys [grid moves]} (parse-input input)
        grid (widen-grid grid)
        robot (u/pos-of #(= % \@) grid)
        state {:grid grid :moves moves :robot robot}
        states (->> state
                    (iterate move-robot')
                    (take-while #(seq (:moves %)))
                    (into []))]
    (loop [idx 0]
      (let [{[move & _] :moves grid :grid robot :robot} (nth states idx)
            {prev-robot :robot [prev-move] :moves} (when (< 0 idx) (nth states (dec idx)))
            prev-robot (if (= prev-robot robot) nil prev-robot)
            grid (cond-> grid prev-robot (assoc-in prev-robot \o))
            prev-move (or prev-move \_)]
        (clear-screen)
        (println idx prev-move move)
        (u/print-grid grid)
        (let [cmd (read-line)]
          (cond
            (= cmd "q")
            nil

            (= cmd "p")
            (recur (max (dec idx) 0))

            :else
            (recur (min (inc idx) (dec (count states))))))))))
