(ns aoc.util-test
  (:require [aoc.util :as u]
            [clojure.test :refer :all]))

(deftest contiguous-lines-test
  (is (= [["123" "456"]
          ["789" "0ab"]]
         (u/contiguous-lines "123\n456\n\n789\n0ab\n")))

  (is (= [["123"] ["456" "789" "0ab"]]
         (u/contiguous-lines "123\n\n456\n789\n0ab\n")))

  (is (= [["123" "456"] ["789" "0ab"]]
         (u/contiguous-lines "123\n456\n\n\n\n789\n0ab\n"))))

(deftest tranpose-test
  (is (= [[1 4] [2 5] [3 6]]
         (u/transpose [[1 2 3] [4 5 6]]))))

(deftest digits-test
  (are [number digits] (= digits (u/digits number))
                       234208 [2 3 4 2 0 8]
                       0 [0]
                       10 [1 0]
                       100 [1 0 0])
  (is (thrown? java.lang.AssertionError (u/digits -123456))))

(deftest char->long-test
  (is (= 0 (u/char->long \0)))
  (is (= 1 (u/char->long \1)))
  (is (= 9 (u/char->long \9)))
  (is (thrown? java.lang.AssertionError (u/char->long \a))))

(deftest digits->long-test
  (are [in out] (= out (u/digits->long in))
                [1 2 3] 123
                [3 2 1] 321
                [0 1 2] 12
                [1 0 0 3] 1003
                '(3 1 4 1 5 9) 314159))

(deftest gdc-test
  (are [a b divisor] (= divisor (u/gcd a b))
                     48 18 6
                     18 48 6
                     17 3 1
                     2 2 2))

(deftest str->grid-test
  (is (= [[\. \. \. \#]
          [\. \^ \. \.]
          [\. \. \# \.]]
         (u/str->grid "...#\n.^..\n..#.\n")))
  (is (= {:height 3 :width 4}
         (meta (u/str->grid "...#\n.^..\n..#.\n")))))

(deftest on-grid?-test
  (let [grid (u/str->grid "...#\n.^..\n..#.\n")]
    (are [pos result] (= result (u/on-grid? grid pos))
         [0 0] true
         [0 3] true
         [2 0] true
         [2 3] true

         [-1 -1] false
         [-1  2] false
         [-1  4] false
         [ 2 -1] false
         [ 2  4] false
         [ 3 -1] false
         [ 3  2] false
         [ 3  4] false)))

(deftest grid-seq-test
  (let [grid (u/str->grid "ab\ncd\n")]
    (is (= [[\a [0 0]]
            [\b [0 1]]
            [\c [1 0]]
            [\d [1 1]]]
           (u/grid-seq grid)))))

(deftest grid-neighbors-test
  (let [grid (u/str->grid "abc\ndef\nghi\n")]
    (are [pos neighbors] (= neighbors (u/grid-neighbors grid pos))
      [0 0] [\b \d \e]
      [0 1] [\a \c \d \e \f]
      [0 2] [\b \e \f]
      [1 0] [\a \b \e \g \h]
      [1 1] [\a \b \c \d \f \g \h \i]
      [1 2] [\b \c \e \h \i]
      [2 0] [\d \e \h]
      [2 1] [\d \e \f \g \i]
      [2 2] [\e \f \h])))

(deftest map-grid-test
  (is (= [[1 2 1]
          [2 1 2]
          [1 2 1]]
         (u/map-grid (fn [n _]
                       (inc n))
                     [[0 1 0]
                      [1 0 1]
                      [0 1 0]])))
  (is (= [["00" "01" "02"]
          ["10" "11" "12"]
          ["20" "21" "22"]]
         (u/map-grid (fn [_ [r c]]
                       (str r c))
                     [[0 1 0]
                      [1 0 1]
                      [0 1 0]])))
  (is (= {:height 2 :width 3}
         (meta (u/map-grid (fn [_ _]) (u/str->grid "...\n...\n"))))))

(deftest grid-height-test
  (testing "when grid has metadata"
    (is (= 2 (-> "...\n...\n" u/str->grid u/grid-height))))
  (testing "when grid has no metadata"
    (is (= 2 (u/grid-height [[\. \. \.] [\. \. \.]])))))

(deftest grid-width-test
  (testing "when grid has metadata"
    (is (= 3 (-> "...\n...\n" u/str->grid u/grid-width))))
  (testing "when grid has no metadata"
    (is (= 3 (u/grid-width [[\. \. \.] [\. \. \.]])))))

(deftest rotate-grid-test
  (let [grid [[:a :b :c]
              [:d :e :f]
              [:g :h :i]]]
    (is (= [[:g :d :a]
            [:h :e :b]
            [:i :f :c]]
           (u/rotate-grid grid)))
    (is (= grid (->> grid (iterate u/rotate-grid) (take 4) first)))))

(deftest flip-grid-test
  (is (= [[:c :b :a]
          [:f :e :d]
          [:i :h :g]]
         (u/flip-grid [[:a :b :c]
                       [:d :e :f]
                       [:g :h :i]]))))

(deftest pos-of-test
  (testing "arity 1"
    (are [grid pos] (= pos (u/pos-of #(= % \@) grid))
                    (u/str->grid "....\n..@.\n....\n") [1 2]
                    (u/str->grid "....\n....\n....\n") nil))
  (testing "arity 2"
    (are [grid pos] (= pos (u/pos-of (fn [e [r c]]
                                       (and (= e \@)
                                            (< 0 r)
                                            (< c 2)))
                                     grid))
                    (u/str->grid "..@.\n..@.\n.@..\n") [2 1]
                    (u/str->grid "..@.\n..@.\n....\n") nil)))

(deftest index-of-test
  (is (= 3 (u/index-of odd? [0 0 0 1 0 0])))
  (is (= 3 (u/index-of odd? 1 [1 0 0 1 0 0]))))

(deftest last-index-of-test
  (is (= 3 (u/last-index-of odd? [0 0 0 1 0 0])))
  (is (= 3 (u/last-index-of odd? 4 [1 0 0 1 0 1]))))
